package com.mediqueue.mediqueue_backend.controller;

import com.mediqueue.mediqueue_backend.dto.PaymentRequest;
import com.mediqueue.mediqueue_backend.dto.PaymentResponse;
import com.mediqueue.mediqueue_backend.service.PaymentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PatchMapping("/appointment/{appointmentId}/pay")
    @PreAuthorize("hasAnyRole('RECEPTIONIST','ADMIN')")
    public PaymentResponse markPaid(@PathVariable("appointmentId") long appointmentId,
                              @RequestBody PaymentRequest req      ) {
        return paymentService.markAsPaid(appointmentId, req);
    }

    @GetMapping("/appointment/{appointmentId}")
    public PaymentResponse getByAppointment(@PathVariable Long appointmentId) {
        return paymentService.getByAppointmentId(appointmentId);
    }

}
