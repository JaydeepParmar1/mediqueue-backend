package com.mediqueue.mediqueue_backend.service;

import com.mediqueue.mediqueue_backend.dto.PaymentRequest;
import com.mediqueue.mediqueue_backend.dto.PaymentResponse;
import com.mediqueue.mediqueue_backend.entity.Payment;
import com.mediqueue.mediqueue_backend.entity.enums.PaymentStatus;
import com.mediqueue.mediqueue_backend.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepo;

    public PaymentService(PaymentRepository paymentRepo) {
        this.paymentRepo = paymentRepo;
    }

    @Transactional
    public PaymentResponse markAsPaid(Long appointmentId, PaymentRequest req) {
        Payment payment = paymentRepo.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new NoSuchElementException("Payment record not found"));

        if (payment.getStatus() == PaymentStatus.PAID) {
            throw new IllegalStateException("Payment is already marked as PAID");
        }

        payment.setMethod(req.getMethod());
        payment.setStatus(PaymentStatus.PAID);
        payment.setPaidAt(LocalDateTime.now());
        paymentRepo.save(payment);

        return toResponse(payment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getByAppointmentId(Long appointmentId) {
        Payment payment = paymentRepo.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new NoSuchElementException("Payment record not found"));
        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(
                p.getId(),
                p.getAppointment().getId(),
                p.getAmount(),
                p.getMethod(),
                p.getStatus(),
                p.getPaidAt()
        );
    }
}