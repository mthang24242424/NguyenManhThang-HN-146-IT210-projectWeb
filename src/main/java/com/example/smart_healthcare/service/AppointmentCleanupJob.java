package com.example.smart_healthcare.service;

import com.example.smart_healthcare.enums.AppointmentStatus;
import com.example.smart_healthcare.repository.AppointmentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentCleanupJob {

    private final AppointmentRepository appointmentRepository;

    // Hướng mở rộng 3: tự động hủy lịch BOOKED đã quá giờ khám.
    @Scheduled(cron = "0 0 0 * * *", zone = "Asia/Ho_Chi_Minh")
    @Transactional
    public void cancelExpiredBookedAppointments() {
        int cancelledCount = appointmentRepository.cancelExpiredBookedAppointments(
                AppointmentStatus.BOOKED,
                AppointmentStatus.CANCELLED,
                LocalDateTime.now()
        );

        if (cancelledCount > 0) {
            log.info("Auto-cancelled {} expired appointments", cancelledCount);
        }
    }
}
