package com.mediqueue.mediqueue_backend.service;

import com.mediqueue.mediqueue_backend.entity.Appointment;
import com.mediqueue.mediqueue_backend.entity.enums.AppointmentStatus;
import com.mediqueue.mediqueue_backend.repository.AppointmentRepository;
import com.mediqueue.mediqueue_backend.repository.RevokedTokenRepository;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
public class QueueScheduler {

    private final AppointmentRepository appointmentRepo;
    private final RevokedTokenRepository revokedTokenRepo;

    public QueueScheduler(AppointmentRepository appointmentRepo,
                          RevokedTokenRepository revokedTokenRepo) {
        this.appointmentRepo = appointmentRepo;
        this.revokedTokenRepo = revokedTokenRepo;
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void markNoShows() {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        List<Appointment> bookedToday = appointmentRepo.findByAppointmentDateAndStatus(today, AppointmentStatus.BOOKED);
        for (Appointment appt : bookedToday) {
            if (appt.getSlotTime() != null) {
                int grace = appt.getDoctor().getGraceMinutes();
                if (now.isAfter(appt.getSlotTime().plusMinutes(grace))) {
                    appt.setStatus(AppointmentStatus.NO_SHOW);
                    appointmentRepo.save(appt);
                }
            }
        }
    }

    @Scheduled(fixedRate = 3600000)
    @Transactional
    public void purgeExpiredTokens() {
        revokedTokenRepo.deleteByExpiresAtBefore(LocalDateTime.now());
    }
}