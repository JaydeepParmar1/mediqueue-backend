package com.mediqueue.mediqueue_backend.controller;

import com.mediqueue.mediqueue_backend.dto.PrescriptionRequest;
import com.mediqueue.mediqueue_backend.dto.PrescriptionResponse;
import com.mediqueue.mediqueue_backend.service.PrescriptionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @PostMapping("/appointment/{appointmentId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    public PrescriptionResponse save(@PathVariable Long appointmentId,
                                     @RequestBody PrescriptionRequest req) {
        return prescriptionService.savePrescription(appointmentId, req);
    }

    @GetMapping("/appointment/{appointmentId}")
    public PrescriptionResponse getByAppointment(@PathVariable Long appointmentId) {
        return prescriptionService.getByAppointmentId(appointmentId);
    }
}