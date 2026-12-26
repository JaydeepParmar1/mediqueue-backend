package com.mediqueue.mediqueue_backend.repository;

import com.mediqueue.mediqueue_backend.entity.Appointment;
import com.mediqueue.mediqueue_backend.entity.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByDoctorIdAndAppointmentDate(Long doctorId, LocalDate date);

    List<Appointment> findByPatientIdOrderByAppointmentDateDescSlotTimeDesc(Long patientId);

    boolean existsByDoctorIdAndAppointmentDateAndSlotTimeAndStatusNot(
            Long doctorId, LocalDate date, LocalTime slotTime, AppointmentStatus status
    );

    long countByDoctorIdAndAppointmentDateAndStatus(
            Long doctorId, LocalDate date, AppointmentStatus status
    );

    long countByDoctorIdAndAppointmentDate(Long doctorId, LocalDate date);

    List<Appointment> findByAppointmentDateAndStatus(LocalDate date, AppointmentStatus status);

    List<Appointment> findByDoctorIdAndAppointmentDateAndStatusOrderByPriorityRankAscEffectiveTimeAsc(
            Long doctorId, LocalDate date, AppointmentStatus status
    );
}