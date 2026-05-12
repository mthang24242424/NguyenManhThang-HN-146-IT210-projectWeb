package com.example.smart_healthcare.dto.response;

import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrescriptionDetailResponse {

    private Long detailId;
    private Long medicineId;
    private String medicineName;
    private String unit;
    private Integer quantity;
    private String dosage;
    private BigDecimal price;
}