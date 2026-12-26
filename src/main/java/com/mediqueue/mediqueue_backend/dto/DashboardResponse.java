package com.mediqueue.mediqueue_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
    private long totalAppointmentsToday;
    private long completedToday;
    private long waitingNow;
    private long inConsultationNow;
    private long noShowsToday;
    private BigDecimal totalRevenue;
}