package com.mediqueue.mediqueue_backend.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QueueBoardResponse {
    private Long doctorId;
    private String doctorName;
    private String roomNo;
    private AppointmentResponse nowServing;
    private List<AppointmentResponse> waitingRoom; // max 4
    private List<AppointmentResponse> lobby;       // checked-in overflow
}