package com.example.smart_healthcare.service;

import com.example.smart_healthcare.dto.response.AppointmentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailNotificationService {

    // Hướng mở rộng 3: mô phỏng gửi email chạy ngầm, không chặn thao tác đặt lịch.
    @Async
    public void sendAppointmentConfirmation(AppointmentResponse appointment) {
        log.info(
                "Sending appointment confirmation email asynchronously: patient={}, doctor={}, time={}",
                appointment.getPatientName(),
                appointment.getDoctorName(),
                appointment.getAppointmentTime()
        );
    }
}
