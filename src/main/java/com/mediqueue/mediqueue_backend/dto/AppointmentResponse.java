package com.mediqueue.mediqueue_backend.dto;



import com.mediqueue.mediqueue_backend.entity.enums.AppointmentStatus;
import com.mediqueue.mediqueue_backend.entity.enums.AppointmentType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentResponse {
    private Long id;
    private Integer tokenNumber;
    private String patientName;
    private String doctorName;
    private LocalDate appointmentDate;
    private LocalTime slotTime;
    private AppointmentType type;
    private AppointmentStatus status;
    private Integer priorityRank;
}
