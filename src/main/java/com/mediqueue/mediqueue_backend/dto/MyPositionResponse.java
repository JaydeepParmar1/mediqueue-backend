package com.mediqueue.mediqueue_backend.dto;


import com.mediqueue.mediqueue_backend.entity.enums.AppointmentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MyPositionResponse {
    private Long appointmentId;
    private Integer tokenNumber;
    private AppointmentStatus status;
    private int peopleAhead;
    private int estimatedWaitMinutes;
}