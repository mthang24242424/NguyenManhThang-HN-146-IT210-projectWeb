package com.example.smart_healthcare.dto.response;

import com.example.smart_healthcare.enums.PrescriptionStatus;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrescriptionResponse {

    private Long prescriptionId;
    private PrescriptionStatus status;
    private LocalDateTime createdAt;

    // Thông tin bệnh nhân
    private String patientName;

    // Thông tin bác sĩ
    private String doctorName;

    // Chi tiết thuốc
    private List<PrescriptionDetailResponse> details;
}