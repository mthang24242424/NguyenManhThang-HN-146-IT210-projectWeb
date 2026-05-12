package com.example.smart_healthcare.dto.response;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalRecordResponse {

    private Long recordId;
    private Long appointmentId;
    private LocalDateTime appointmentTime;

    // Thông tin bác sĩ
    private String doctorName;
    private String specialtyName;

    // Kết quả khám
    private String diagnosis;
    private String notes;
    private LocalDateTime createdAt;

    // Chi tiết đơn thuốc
    private List<PrescriptionDetailResponse> medicines;

    // Xét nghiệm
    private List<MedicalTestResponse> tests;
}