package com.mediqueue.mediqueue_backend.dto;



import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WalkInRequest {
    private Long doctorId;
    private String patientName;
    private String patientEmail;
    private String patientPhone;
    private boolean emergency;
}