package com.example.smart_healthcare.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrescriptionDetailRequest {

    @NotNull(message = "Vui lòng chọn thuốc")
    private Long medicineId;

    @NotNull(message = "Số lượng không được để trống")
    @Min(value = 1, message = "Số lượng tối thiểu là 1")
    private Integer quantity;

    @NotBlank(message = "Liều dùng không được để trống")
    private String dosage;
}