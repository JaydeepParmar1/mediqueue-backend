package com.mediqueue.mediqueue_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name="prescriptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Prescription {

    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="appointment_id",nullable = false,unique=true)
    private Appointment appointment;

    @Column(nullable=false,columnDefinition="TEXT")
    private String diagnosis;

    @Column(nullable=false,columnDefinition = "TEXT")
    private String medicines;

    @Column(columnDefinition = "TEXT")
    private String notes;

    private LocalDate followUpDate;
}
