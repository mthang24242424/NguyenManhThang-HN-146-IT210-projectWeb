package com.example.smart_healthcare.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminDashboardStatsResponse {

    private long bookedAppointments;
    private long completedAppointments;
    private long cancelledAppointments;
    private long pendingPrescriptions;
    private BigDecimal currentMonthRevenue;
    private List<DoctorVisitStatsResponse> topDoctors;
}
