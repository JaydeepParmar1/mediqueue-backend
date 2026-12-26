package com.mediqueue.mediqueue_backend.controller;

import com.mediqueue.mediqueue_backend.dto.DoctorRequest;
import com.mediqueue.mediqueue_backend.dto.DoctorResponse;
import com.mediqueue.mediqueue_backend.dto.ScheduleRequest;
import com.mediqueue.mediqueue_backend.dto.SlotResponse;
import com.mediqueue.mediqueue_backend.entity.DoctorSchedule;
import com.mediqueue.mediqueue_backend.service.DoctorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping
    public List<DoctorResponse> getAll(@RequestParam(required = false) String specialization) {
        return doctorService.getAllDoctors(specialization);
    }

    @GetMapping("/{id}")
    public DoctorResponse getById(@PathVariable Long id) {
        return doctorService.getDoctorById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DoctorResponse> create(@RequestBody DoctorRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(doctorService.createDoctor(req));
    }

    @PostMapping("/{id}/schedules")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DoctorSchedule> saveSchedule(@PathVariable Long id,
                                                       @RequestBody ScheduleRequest req) {
        return ResponseEntity.ok(doctorService.saveSchedule(id, req));
    }

    @GetMapping("/{id}/slots")
    public List<SlotResponse> getSlots(@PathVariable Long id,
                                       @RequestParam LocalDate date) {
        return doctorService.getAvailableSlots(id, date);
    }
}
