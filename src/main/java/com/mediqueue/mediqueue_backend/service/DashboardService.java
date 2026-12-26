package com.mediqueue.mediqueue_backend.service;

import com.mediqueue.mediqueue_backend.dto.DashboardResponse;
import com.mediqueue.mediqueue_backend.entity.Appointment;
import com.mediqueue.mediqueue_backend.entity.Payment;
import com.mediqueue.mediqueue_backend.entity.enums.AppointmentStatus;
import com.mediqueue.mediqueue_backend.entity.enums.PaymentStatus;
import com.mediqueue.mediqueue_backend.repository.AppointmentRepository;
import com.mediqueue.mediqueue_backend.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class DashboardService {

    private final AppointmentRepository appointmentRepo;
    private final PaymentRepository paymentRepo;

    public DashboardService(AppointmentRepository appointmentRepo, PaymentRepository paymentRepo) {
        this.appointmentRepo = appointmentRepo;
        this.paymentRepo = paymentRepo;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getLiveStats() {
        LocalDate today = LocalDate.now();
        List<Appointment> todayList = appointmentRepo.findAll().stream()
                .filter(a -> today.equals(a.getAppointmentDate()))
                .toList();

        long total = todayList.size();
        long completed = todayList.stream().filter(a -> a.getStatus() == AppointmentStatus.COMPLETED).count();
        long waiting = todayList.stream().filter(a ->
                a.getStatus() == AppointmentStatus.IN_WAITING_ROOM || a.getStatus() == AppointmentStatus.CHECKED_IN
        ).count();
        long inConsult = todayList.stream().filter(a -> a.getStatus() == AppointmentStatus.IN_CONSULTATION).count();
        long noShows = todayList.stream().filter(a -> a.getStatus() == AppointmentStatus.NO_SHOW).count();

        BigDecimal revenue = paymentRepo.findByStatus(PaymentStatus.PAID).stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardResponse(total, completed, waiting, inConsult, noShows, revenue);
    }
}
