package com.mediqueue.mediqueue_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DoctorRequest {
    private String name;
    private String email;
    private String phone;
    private String password;
    private Integer experienceYears;
    private BigDecimal consultationFee;
    private String roomNo;
    private Set<Long> specializationIds;
}
