package com.mediqueue.mediqueue_backend.service;

import com.mediqueue.mediqueue_backend.dto.AppointmentResponse;
import com.mediqueue.mediqueue_backend.dto.BookAppointmentRequest;
import com.mediqueue.mediqueue_backend.dto.WalkInRequest;
import com.mediqueue.mediqueue_backend.entity.Appointment;
import com.mediqueue.mediqueue_backend.entity.Doctor;
import com.mediqueue.mediqueue_backend.entity.Payment;
import com.mediqueue.mediqueue_backend.entity.User;
import com.mediqueue.mediqueue_backend.entity.enums.AppointmentStatus;
import com.mediqueue.mediqueue_backend.entity.enums.AppointmentType;
import com.mediqueue.mediqueue_backend.entity.enums.PaymentStatus;
import com.mediqueue.mediqueue_backend.entity.enums.Role;
import com.mediqueue.mediqueue_backend.repository.AppointmentRepository;
import com.mediqueue.mediqueue_backend.repository.DoctorRepository;
import com.mediqueue.mediqueue_backend.repository.PaymentRepository;
import com.mediqueue.mediqueue_backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class AppointmentService {
    private final AppointmentRepository appointmentRepo;
    private final DoctorRepository doctorRepo;
    private final UserRepository userRepo;
    private final PaymentRepository paymentRepo;
    private final QueueEngineService queueEngineService;
    private final PasswordEncoder passwordEncoder;

    public AppointmentService(
            AppointmentRepository appointmentRepo,
            DoctorRepository doctorRepo,
            UserRepository userRepo,
            PaymentRepository paymentRepo,
            QueueEngineService queueEngineService,
            PasswordEncoder passwordEncoder
    ) {
        this.appointmentRepo = appointmentRepo;
        this.doctorRepo = doctorRepo;
        this.userRepo = userRepo;
        this.paymentRepo = paymentRepo;
        this.queueEngineService = queueEngineService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AppointmentResponse bookAppointment(String patientEmail, BookAppointmentRequest req) {
        if (req.getAppointmentDate() == null || req.getSlotTime() == null) {
            throw new IllegalStateException("Appointment date and/or slot time cannot be null");
        }

        LocalDateTime slotDateTime = LocalDateTime.of(req.getAppointmentDate(), req.getSlotTime());
        if (slotDateTime.isBefore(LocalDateTime.now().plusHours(1))) {
            throw new IllegalStateException("Appointment must be booked at least 1 hour before the slot time");
        }

        User patient = userRepo.findByEmail(patientEmail)
                .orElseThrow(() -> new NoSuchElementException("Patient Not Found"));
        Doctor doctor = doctorRepo.findById(req.getDoctorId())
                .orElseThrow(() -> new NoSuchElementException("Doctor Not Found"));

        boolean taken = appointmentRepo.existsByDoctorIdAndAppointmentDateAndSlotTimeAndStatusNot(
                doctor.getId(), req.getAppointmentDate(), req.getSlotTime(), AppointmentStatus.CANCELLED
        );

        if (taken) {
            throw new IllegalStateException("Slot Already Booked");
        }

        int nextToken = (int) appointmentRepo.countByDoctorIdAndAppointmentDate(
                doctor.getId(), req.getAppointmentDate()
        ) + 1;

        Appointment appt = new Appointment();
        appt.setPatient(patient);
        appt.setDoctor(doctor);
        appt.setAppointmentDate(req.getAppointmentDate());
        appt.setSlotTime(req.getSlotTime());
        appt.setEffectiveTime(LocalDateTime.of(req.getAppointmentDate(), req.getSlotTime()));
        appt.setStatus(AppointmentStatus.BOOKED);
        appt.setTokenNumber(nextToken);
        appt.setType(AppointmentType.BOOKED);
        appt.setPriorityRank(2);
        appointmentRepo.save(appt);

        createPendingPayment(appt, doctor);
        return queueEngineService.toResponse(appt);
    }

    private void createPendingPayment(Appointment appt, Doctor doctor) {
        Payment payment = new Payment();
        payment.setAppointment(appt);
        payment.setAmount(doctor.getConsultationFee());
        payment.setStatus(PaymentStatus.PENDING);
        paymentRepo.save(payment);
    }

    @Transactional
    public AppointmentResponse checkIn(Long appointmentId) {
        Appointment appt = appointmentRepo.findById(appointmentId)
                .orElseThrow(() -> new NoSuchElementException("Appointment Not Found"));
        if (appt.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalStateException("Only booked appointments can be checked in");
        }

        appt.setStatus(AppointmentStatus.CHECKED_IN);
        appointmentRepo.save(appt);

        queueEngineService.promoteWaitingRoom(appt.getDoctor().getId(), appt.getAppointmentDate());
        return queueEngineService.toResponse(appt);
    }

    @Transactional
    public AppointmentResponse registerWalkIn(WalkInRequest req) {
        Doctor doctor = doctorRepo.findById(req.getDoctorId())
                .orElseThrow(() -> new NoSuchElementException("Doctor Not Found"));
        User patient = userRepo.findByEmail(req.getPatientEmail()).orElseGet(
                () -> {
                    User u = new User();
                    u.setName(req.getPatientName());
                    u.setEmail(req.getPatientEmail());
                    u.setPhone(req.getPatientPhone());
                    u.setPassword(passwordEncoder.encode("walkin123"));
                    u.setRole(Role.PATIENT);
                    return userRepo.save(u);
                }
        );
        LocalDate today = LocalDate.now();
        int nextToken = (int) appointmentRepo.countByDoctorIdAndAppointmentDate(
                doctor.getId(), today
        ) + 1;

        Appointment appt = new Appointment();
        appt.setPatient(patient);
        appt.setDoctor(doctor);
        appt.setAppointmentDate(today);
        appt.setSlotTime(null);
        appt.setEffectiveTime(LocalDateTime.now());
        appt.setStatus(AppointmentStatus.CHECKED_IN);
        appt.setTokenNumber(nextToken);
        appt.setType(req.isEmergency() ? AppointmentType.EMERGENCY : AppointmentType.WALK_IN);
        appt.setPriorityRank(req.isEmergency() ? 1 : 3);
        appointmentRepo.save(appt);

        createPendingPayment(appt, doctor);
        queueEngineService.promoteWaitingRoom(appt.getDoctor().getId(), today);
        return queueEngineService.toResponse(appt);
    }

    @Transactional
    public AppointmentResponse cancel(Long appointmentId) {
        Appointment appt = appointmentRepo.findById(appointmentId)
                .orElseThrow(() -> new NoSuchElementException("Appointment Not Found"));
        if (appt.getStatus() == AppointmentStatus.COMPLETED || appt.getStatus() == AppointmentStatus.IN_CONSULTATION) {
            throw new IllegalStateException("Cannot cancel an active or completed appointment");
        }
        appt.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepo.save(appt);
        queueEngineService.promoteWaitingRoom(appt.getDoctor().getId(), appt.getAppointmentDate());
        return queueEngineService.toResponse(appt);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getMyAppointments(String patientEmail) {
        User patient = userRepo.findByEmail(patientEmail)
                .orElseThrow(() -> new NoSuchElementException("Patient Not Found"));

        return appointmentRepo.findByPatientIdOrderByAppointmentDateDescSlotTimeDesc(patient.getId())
                .stream()
                .map(queueEngineService::toResponse)
                .toList();
    }
}