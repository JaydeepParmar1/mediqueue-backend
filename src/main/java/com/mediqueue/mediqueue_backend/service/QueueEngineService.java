package com.mediqueue.mediqueue_backend.service;



import com.mediqueue.mediqueue_backend.dto.AppointmentResponse;
import com.mediqueue.mediqueue_backend.dto.MyPositionResponse;
import com.mediqueue.mediqueue_backend.dto.QueueBoardResponse;
import com.mediqueue.mediqueue_backend.entity.Appointment;
import com.mediqueue.mediqueue_backend.entity.Doctor;
import com.mediqueue.mediqueue_backend.entity.enums.AppointmentStatus;
import com.mediqueue.mediqueue_backend.repository.AppointmentRepository;
import com.mediqueue.mediqueue_backend.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class QueueEngineService {

    private final AppointmentRepository appointmentRepo;
    private final DoctorRepository doctorRepo;

    public QueueEngineService(AppointmentRepository appointmentRepo, DoctorRepository doctorRepo) {
        this.appointmentRepo = appointmentRepo;
        this.doctorRepo = doctorRepo;
    }

    // Promotes highest-priority CHECKED_IN patients into WAITING_ROOM up to capacity (4)
    @Transactional
    public void promoteWaitingRoom(Long doctorId, LocalDate date) {
        Doctor doctor = doctorRepo.findById(doctorId)
                .orElseThrow(() -> new NoSuchElementException("Doctor not found"));

        long currentInRoom = appointmentRepo.countByDoctorIdAndAppointmentDateAndStatus(
                doctorId, date, AppointmentStatus.IN_WAITING_ROOM
        );

        int openSpots = doctor.getWaitingRoomCapacity() - (int) currentInRoom;
        if (openSpots <= 0) return;

        List<Appointment> lobby = appointmentRepo
                .findByDoctorIdAndAppointmentDateAndStatusOrderByPriorityRankAscEffectiveTimeAsc(
                        doctorId, date, AppointmentStatus.CHECKED_IN
                );

        for (int i = 0; i < Math.min(openSpots, lobby.size()); i++) {
            lobby.get(i).setStatus(AppointmentStatus.IN_WAITING_ROOM);
            appointmentRepo.save(lobby.get(i));
        }
    }

    // Doctor presses "Call Next"
    @Transactional
    public AppointmentResponse callNext(Long doctorId) {
        LocalDate today = LocalDate.now();

        // 1. Mark any currently IN_CONSULTATION patient as COMPLETED
        List<Appointment> active = appointmentRepo
                .findByDoctorIdAndAppointmentDateAndStatusOrderByPriorityRankAscEffectiveTimeAsc(
                        doctorId, today, AppointmentStatus.IN_CONSULTATION
                );
        for (Appointment curr : active) {
            curr.setStatus(AppointmentStatus.COMPLETED);
            appointmentRepo.save(curr);
        }

        // 2. Make sure waiting room is topped up
        promoteWaitingRoom(doctorId, today);

        // 3. Pick highest-priority patient from WAITING_ROOM
        List<Appointment> waiting = appointmentRepo
                .findByDoctorIdAndAppointmentDateAndStatusOrderByPriorityRankAscEffectiveTimeAsc(
                        doctorId, today, AppointmentStatus.IN_WAITING_ROOM
                );

        if (waiting.isEmpty()) {
            throw new IllegalStateException("No patients waiting in the queue");
        }

        Appointment next = waiting.get(0);
        next.setStatus(AppointmentStatus.IN_CONSULTATION);
        appointmentRepo.save(next);

        // 4. Refill the freed waiting-room spot from the lobby
        promoteWaitingRoom(doctorId, today);

        return toResponse(next);
    }

    @Transactional(readOnly = true)
    public QueueBoardResponse getTodayBoard(Long doctorId) {
        Doctor doctor = doctorRepo.findById(doctorId)
                .orElseThrow(() -> new NoSuchElementException("Doctor not found"));
        LocalDate today = LocalDate.now();

        List<Appointment> inConsult = appointmentRepo
                .findByDoctorIdAndAppointmentDateAndStatusOrderByPriorityRankAscEffectiveTimeAsc(
                        doctorId, today, AppointmentStatus.IN_CONSULTATION
                );
        List<Appointment> waitingRoom = appointmentRepo
                .findByDoctorIdAndAppointmentDateAndStatusOrderByPriorityRankAscEffectiveTimeAsc(
                        doctorId, today, AppointmentStatus.IN_WAITING_ROOM
                );
        List<Appointment> lobby = appointmentRepo
                .findByDoctorIdAndAppointmentDateAndStatusOrderByPriorityRankAscEffectiveTimeAsc(
                        doctorId, today, AppointmentStatus.CHECKED_IN
                );

        AppointmentResponse nowServing = inConsult.isEmpty() ? null : toResponse(inConsult.get(0));

        return new QueueBoardResponse(
                doctor.getId(),
                doctor.getUser().getName(),
                doctor.getRoomNo(),
                nowServing,
                waitingRoom.stream().map(this::toResponse).toList(),
                lobby.stream().map(this::toResponse).toList()
        );
    }

    @Transactional(readOnly = true)
    public MyPositionResponse getMyPosition(Long appointmentId) {
        Appointment appt = appointmentRepo.findById(appointmentId)
                .orElseThrow(() -> new NoSuchElementException("Appointment not found"));

        if (appt.getStatus() == AppointmentStatus.IN_CONSULTATION) {
            return new MyPositionResponse(appt.getId(), appt.getTokenNumber(), appt.getStatus(), 0, 0);
        }

        Long doctorId = appt.getDoctor().getId();
        LocalDate date = appt.getAppointmentDate();

        List<Appointment> waiting = appointmentRepo
                .findByDoctorIdAndAppointmentDateAndStatusOrderByPriorityRankAscEffectiveTimeAsc(
                        doctorId, date, AppointmentStatus.IN_WAITING_ROOM
                );
        List<Appointment> lobby = appointmentRepo
                .findByDoctorIdAndAppointmentDateAndStatusOrderByPriorityRankAscEffectiveTimeAsc(
                        doctorId, date, AppointmentStatus.CHECKED_IN
                );

        int peopleAhead = 0;
        boolean found = false;

        for (Appointment a : waiting) {
            if (a.getId().equals(appointmentId)) { found = true; break; }
            peopleAhead++;
        }
        if (!found) {
            for (Appointment a : lobby) {
                if (a.getId().equals(appointmentId)) { found = true; break; }
                peopleAhead++;
            }
        }

        int estimatedWait = found ? peopleAhead * 15 : 0;
        return new MyPositionResponse(appt.getId(), appt.getTokenNumber(), appt.getStatus(), peopleAhead, estimatedWait);
    }

    public AppointmentResponse toResponse(Appointment a) {
        return new AppointmentResponse(
                a.getId(),
                a.getTokenNumber(),
                a.getPatient().getName(),
                a.getDoctor().getUser().getName(),
                a.getAppointmentDate(),
                a.getSlotTime(),
                a.getType(),
                a.getStatus(),
                a.getPriorityRank()
        );
    }
}