package com.example.smart_healthcare.dto.response;

import com.example.smart_healthcare.enums.TestStatus;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalTestResponse {

    private Long testId;
    private String testTypeName;
    private String result;
    private TestStatus status;
}