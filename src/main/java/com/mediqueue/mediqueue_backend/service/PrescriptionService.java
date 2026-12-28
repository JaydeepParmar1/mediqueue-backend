package com.mediqueue.mediqueue_backend.service;

import com.mediqueue.mediqueue_backend.dto.PrescriptionRequest;
import com.mediqueue.mediqueue_backend.dto.PrescriptionResponse;
import com.mediqueue.mediqueue_backend.entity.Appointment;
import com.mediqueue.mediqueue_backend.entity.Prescription;
import com.mediqueue.mediqueue_backend.entity.enums.AppointmentStatus;
import com.mediqueue.mediqueue_backend.repository.AppointmentRepository;
import com.mediqueue.mediqueue_backend.repository.PrescriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepo;
    private final AppointmentRepository appointmentRepo;
    private final QueueEngineService queueEngineService;

    public PrescriptionService(PrescriptionRepository prescriptionRepo,
                               AppointmentRepository appointmentRepo,
                               QueueEngineService queueEngineService) {
        this.prescriptionRepo = prescriptionRepo;
        this.appointmentRepo = appointmentRepo;
        this.queueEngineService = queueEngineService;
    }

    @Transactional
    public PrescriptionResponse savePrescription(Long appointmentId, PrescriptionRequest req) {
        Appointment appt = appointmentRepo.findById(appointmentId)
                .orElseThrow(() -> new NoSuchElementException("Appointment not found"));

        Prescription p = prescriptionRepo.findByAppointmentId(appointmentId)
                .orElseGet(Prescription::new);

        p.setAppointment(appt);
        p.setDiagnosis(req.getDiagnosis());
        p.setMedicines(req.getMedicines());
        p.setNotes(req.getNotes());
        p.setFollowUpDate(req.getFollowUpDate());
        prescriptionRepo.save(p);

        if (appt.getStatus() == AppointmentStatus.IN_CONSULTATION) {
            appt.setStatus(AppointmentStatus.COMPLETED);
            appt.setCompletedAt(LocalDateTime.now());
            appointmentRepo.save(appt);
            queueEngineService.promoteWaitingRoom(appt.getDoctor().getId(), appt.getAppointmentDate());
        }

        return toResponse(p);
    }

    @Transactional(readOnly = true)
    public PrescriptionResponse getByAppointmentId(Long appointmentId) {
        Prescription p = prescriptionRepo.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new NoSuchElementException("Prescription not found for this appointment"));
        return toResponse(p);
    }

    private PrescriptionResponse toResponse(Prescription p) {
        return new PrescriptionResponse(
                p.getId(),
                p.getAppointment().getId(),
                p.getAppointment().getDoctor().getUser().getName(),
                p.getAppointment().getPatient().getName(),
                p.getDiagnosis(),
                p.getMedicines(),
                p.getNotes(),
                p.getFollowUpDate()
        );
    }
}