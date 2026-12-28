package com.mediqueue.mediqueue_backend.service;


import com.mediqueue.mediqueue_backend.dto.DoctorRequest;
import com.mediqueue.mediqueue_backend.dto.DoctorResponse;
import com.mediqueue.mediqueue_backend.dto.ScheduleRequest;
import com.mediqueue.mediqueue_backend.dto.SlotResponse;
import com.mediqueue.mediqueue_backend.entity.*;
import com.mediqueue.mediqueue_backend.entity.enums.AppointmentStatus;
import com.mediqueue.mediqueue_backend.entity.enums.Role;
import com.mediqueue.mediqueue_backend.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepo;
    private final UserRepository userRepo;
    private final SpecializationRepository specRepo;
    private final DoctorScheduleRepository scheduleRepo;
    private final AppointmentRepository appointmentRepo;
    private final PasswordEncoder passwordEncoder;

    public DoctorService(DoctorRepository doctorRepo,
                         UserRepository userRepo,
                         SpecializationRepository specRepo,
                         DoctorScheduleRepository scheduleRepo,
                         AppointmentRepository appointmentRepo,
                         PasswordEncoder passwordEncoder) {
        this.doctorRepo = doctorRepo;
        this.userRepo = userRepo;
        this.specRepo = specRepo;
        this.scheduleRepo = scheduleRepo;
        this.appointmentRepo = appointmentRepo;
        this.passwordEncoder = passwordEncoder;
    }

    // --- Specializations ---
    public List<Specialization> getAllSpecializations() {
        return specRepo.findAll();
    }

    @Transactional
    public Specialization createSpecialization(String name) {
        if (specRepo.existsByNameIgnoreCase(name)) {
            throw new IllegalStateException("Specialization already exists: " + name);
        }
        Specialization spec = new Specialization();
        spec.setName(name);
        return specRepo.save(spec);
    }

    // --- Doctors ---
    @Transactional(readOnly = true)
    public List<DoctorResponse> getAllDoctors(String specialization) {
        return doctorRepo.findAll().stream()
                .filter(doc -> specialization == null || specialization.isBlank() ||
                        doc.getSpecializations().stream()
                                .anyMatch(s -> s.getName().equalsIgnoreCase(specialization)))
                .map(this::toDoctorResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DoctorResponse getDoctorById(Long id) {
        Doctor doc = doctorRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Doctor not found"));
        return toDoctorResponse(doc);
    }

    @Transactional
    public DoctorResponse createDoctor(DoctorRequest req) {
        if (userRepo.existsByEmail(req.getEmail())) {
            throw new IllegalStateException("Email already registered");
        }

        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setPhone(req.getPhone());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(Role.DOCTOR);
        userRepo.save(user);

        Set<Specialization> specs = new HashSet<>(specRepo.findAllById(req.getSpecializationIds()));

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setExperienceYears(req.getExperienceYears());
        doctor.setConsultationFee(req.getConsultationFee());
        doctor.setRoomNo(req.getRoomNo());
        doctor.setSpecializations(specs);
        doctorRepo.save(doctor);

        return toDoctorResponse(doctor);
    }

    // --- Schedules ---
    @Transactional
    public DoctorSchedule saveSchedule(Long doctorId, ScheduleRequest req) {
        Doctor doctor = doctorRepo.findById(doctorId)
                .orElseThrow(() -> new NoSuchElementException("Doctor not found"));

        DoctorSchedule schedule = scheduleRepo
                .findByDoctorIdAndDayOfWeek(doctorId, req.getDayOfWeek())
                .orElseGet(DoctorSchedule::new);

        schedule.setDoctor(doctor);
        schedule.setDayOfWeek(req.getDayOfWeek());
        schedule.setStartTime(req.getStartTime());
        schedule.setEndTime(req.getEndTime());
        schedule.setSlotMinutes(req.getSlotMinutes() != null ? req.getSlotMinutes() : 15);

        return scheduleRepo.save(schedule);
    }

    @Transactional(readOnly = true)
    public List<SlotResponse> getAvailableSlots(Long doctorId, LocalDate date) {
        Optional<DoctorSchedule> scheduleOpt =
                scheduleRepo.findByDoctorIdAndDayOfWeek(doctorId, date.getDayOfWeek());

        if (scheduleOpt.isEmpty()) {
            return List.of();
        }

        DoctorSchedule schedule = scheduleOpt.get();

        Set<LocalTime> bookedTimes = new HashSet<>();
        for (Appointment appt : appointmentRepo.findByDoctorIdAndAppointmentDate(doctorId, date)) {
            if (appt.getSlotTime() != null && appt.getStatus() != AppointmentStatus.CANCELLED) {
                bookedTimes.add(appt.getSlotTime());
            }
        }

        LocalDateTime cutoff = LocalDateTime.now().plusHours(1);
        List<SlotResponse> slots = new ArrayList<>();
        LocalTime current = schedule.getStartTime();
        int step = schedule.getSlotMinutes();

        while (current.plusMinutes(step).compareTo(schedule.getEndTime()) <= 0) {
            LocalDateTime slotDateTime = LocalDateTime.of(date, current);
            boolean isAvailable = !slotDateTime.isBefore(cutoff) && !bookedTimes.contains(current);
            slots.add(new SlotResponse(current, isAvailable));
            current = current.plusMinutes(step);
        }

        return slots;
    }

    private DoctorResponse toDoctorResponse(Doctor doc) {
        List<String> specNames = doc.getSpecializations().stream()
                .map(Specialization::getName)
                .sorted()
                .toList();

        return new DoctorResponse(
                doc.getId(),
                doc.getUser().getName(),
                doc.getUser().getEmail(),
                doc.getUser().getPhone(),
                doc.getExperienceYears(),
                doc.getConsultationFee(),
                doc.getRoomNo(),
                specNames
        );
    }
}
