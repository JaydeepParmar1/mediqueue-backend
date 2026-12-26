package com.mediqueue.mediqueue_backend.entity;

import com.mediqueue.mediqueue_backend.entity.enums.AppointmentStatus;
import com.mediqueue.mediqueue_backend.entity.enums.AppointmentType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(
        name="appointments",
        uniqueConstraints = @UniqueConstraint(
                name="uk_doctor_date_slot",
                columnNames={"doctor_id","appointment_date","slot_time"}
        )
)
@Getter
@Setter
@NoArgsConstructor
public class Appointment {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="patient_id",nullable=false)
    private User patient;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="doctor_id",nullable=false)
    private Doctor doctor;

    @Column(name="appointment_date",nullable=false)
    private LocalDate appointmentDate;

    @Column(name="slot_time")
    private LocalTime slotTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private AppointmentStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private AppointmentType type;

    private Integer tokenNumber;

    @Column(name="priority_rank",nullable=false)
    private Integer priorityRank=2;

    @Column(name="effective_time")
    private LocalDateTime effectiveTime;

    @Column(nullable = false)
    private Integer expectedDuration = 15;

    private LocalDateTime checkedInAt;
    private LocalDateTime calledAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    @Version
    private Integer version;
}
