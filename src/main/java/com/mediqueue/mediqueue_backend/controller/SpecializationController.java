package com.mediqueue.mediqueue_backend.controller;



import com.mediqueue.mediqueue_backend.entity.Specialization;
import com.mediqueue.mediqueue_backend.service.DoctorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/specializations")
public class SpecializationController {

    private final DoctorService doctorService;

    public SpecializationController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping
    public List<Specialization> getAll() {
        return doctorService.getAllSpecializations();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Specialization> create(@RequestBody Map<String, String> body) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(doctorService.createSpecialization(body.get("name")));
    }
}
