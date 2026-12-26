package com.mediqueue.mediqueue_backend.controller;

import com.mediqueue.mediqueue_backend.dto.AppointmentResponse;
import com.mediqueue.mediqueue_backend.dto.MyPositionResponse;
import com.mediqueue.mediqueue_backend.dto.QueueBoardResponse;
import com.mediqueue.mediqueue_backend.service.QueueEngineService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/queue")
public class QueueController {

    private final QueueEngineService queueEngine;

    public QueueController(QueueEngineService queueEngine) {
        this.queueEngine = queueEngine;
    }

    @GetMapping("/doctor/{doctorId}/today")
    public QueueBoardResponse getTodayBoard(@PathVariable Long doctorId) {
        return queueEngine.getTodayBoard(doctorId);
    }

    @PostMapping("/doctor/{doctorId}/call-next")
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    public AppointmentResponse callNext(@PathVariable Long doctorId) {
        return queueEngine.callNext(doctorId);
    }

    @GetMapping("/my-position/{appointmentId}")
    public MyPositionResponse getMyPosition(@PathVariable Long appointmentId) {
        return queueEngine.getMyPosition(appointmentId);
    }
}