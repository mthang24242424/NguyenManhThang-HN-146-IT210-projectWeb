package com.example.smart_healthcare.dto.response;

import com.example.smart_healthcare.enums.AppointmentStatus;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentResponse {

    private Long appointmentId;
    private LocalDateTime appointmentTime;
    private AppointmentStatus status;
    private String reason;

    // Thông tin bệnh nhân
    private Long patientId;
    private String patientName;

    // Thông tin bác sĩ
    private Long doctorId;
    private String doctorName;
    private String specialtyName;
}