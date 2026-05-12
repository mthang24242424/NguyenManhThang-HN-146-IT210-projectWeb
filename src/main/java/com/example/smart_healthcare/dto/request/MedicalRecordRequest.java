package com.example.smart_healthcare.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalRecordRequest {

    @NotNull(message = "Thiếu appointment ID")
    private Long appointmentId;

    @NotBlank(message = "Kết quả chẩn đoán không được để trống")
    private String diagnosis;

    private String notes;

    // Danh sách thuốc kê đơn
    @NotEmpty(message = "Đơn thuốc phải có ít nhất 1 loại thuốc")
    private List<PrescriptionDetailRequest> medicines;

    // Danh sách xét nghiệm (tuỳ chọn)
    private List<Long> testTypeIds;
}