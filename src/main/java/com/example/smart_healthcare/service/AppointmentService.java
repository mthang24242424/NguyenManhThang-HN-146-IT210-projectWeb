package com.example.smart_healthcare.service;

import com.example.smart_healthcare.dto.request.AppointmentRequest;
import com.example.smart_healthcare.dto.response.AppointmentResponse;
import com.example.smart_healthcare.enums.AppointmentStatus;
import com.example.smart_healthcare.model.*;
import com.example.smart_healthcare.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final EmailNotificationService emailNotificationService;

    // CORE-05: Đặt lịch khám
    @Transactional
    public AppointmentResponse bookAppointment(Long patientId,
                                               AppointmentRequest request) {
        // Kiểm tra không đặt lịch quá khứ (CORE-05)
        if (request.getAppointmentTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Không thể đặt lịch trong quá khứ");
        }

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Bác sĩ không tồn tại"));

        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Bệnh nhân không tồn tại"));

        // Kiểm tra slot đã bị đặt chưa (CORE-05 - chống xung đột)
        boolean slotTaken = appointmentRepository
                .existsByDoctorDoctorIdAndAppointmentTimeAndStatusNot(
                        request.getDoctorId(),
                        request.getAppointmentTime(),
                        AppointmentStatus.CANCELLED
                );

        if (slotTaken) {
            throw new RuntimeException(
                    "Khung giờ này đã được đặt, vui lòng chọn giờ khác");
        }

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .appointmentTime(request.getAppointmentTime())
                .reason(request.getReason())
                .status(AppointmentStatus.BOOKED)
                .build();

        appointment = appointmentRepository.save(appointment);
        AppointmentResponse response = mapToResponse(appointment);
        emailNotificationService.sendAppointmentConfirmation(response);
        return response;
    }

    // CORE-09: Hủy lịch hen
    @Transactional
    public void cancelAppointment(Long appointmentId, Long patientId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Lịch hẹn không tồn tại"));

        // Kiểm tra lịch thuộc bệnh nhân này
        if (!appointment.getPatient().getUserId().equals(patientId)) {
            throw new RuntimeException("Bạn không có quyền hủy lịch này");
        }

        // Chỉ hủy được lịch BOOKED
        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new RuntimeException(
                    "Không thể hủy lịch ở trạng thái: " + appointment.getStatus());
        }

        // Kiểm tra còn trước 24 giờ không (CORE-09)
        if (appointment.getAppointmentTime()
                .isBefore(LocalDateTime.now().plusHours(24))) {
            throw new RuntimeException(
                    "Chỉ được hủy lịch trước 24 giờ so với giờ khám");
        }

        // Cập nhật -> CANCELLED (slot tự động được giải phóng - CORE-09)
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
    }

    // Lấy danh sách lịch hẹn của bệnh nhân
    public List<AppointmentResponse> getPatientAppointments(Long patientId) {
        return appointmentRepository
                .findByPatientIdWithDetails(patientId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Lấy danh sách slot còn trống của bác sĩ trong ngày
    public List<LocalDateTime> getAvailableSlots(Long doctorId,
                                                 LocalDateTime date) {
        List<LocalDateTime> allSlots = List.of(
                date.withHour(8).withMinute(0).withSecond(0).withNano(0),
                date.withHour(8).withMinute(30).withSecond(0).withNano(0),
                date.withHour(9).withMinute(0).withSecond(0).withNano(0),
                date.withHour(9).withMinute(30).withSecond(0).withNano(0),
                date.withHour(10).withMinute(0).withSecond(0).withNano(0),
                date.withHour(10).withMinute(30).withSecond(0).withNano(0),
                date.withHour(11).withMinute(0).withSecond(0).withNano(0),
                date.withHour(11).withMinute(30).withSecond(0).withNano(0),
                date.withHour(13).withMinute(0).withSecond(0).withNano(0),
                date.withHour(13).withMinute(30).withSecond(0).withNano(0),
                date.withHour(14).withMinute(0).withSecond(0).withNano(0),
                date.withHour(14).withMinute(30).withSecond(0).withNano(0),
                date.withHour(15).withMinute(0).withSecond(0).withNano(0),
                date.withHour(15).withMinute(30).withSecond(0).withNano(0),
                date.withHour(16).withMinute(0).withSecond(0).withNano(0),
                date.withHour(16).withMinute(30).withSecond(0).withNano(0)
        );

        // Lọc slot chưa bị đặt và chưa quá
        return allSlots.stream()
                .filter(slot -> slot.isAfter(LocalDateTime.now()))
                .filter(slot -> !appointmentRepository
                        .existsByDoctorDoctorIdAndAppointmentTimeAndStatusNot(
                                doctorId,
                                slot,
                                AppointmentStatus.CANCELLED
                        ))
                .collect(Collectors.toList());
    }

    // Helper: Map Appointment -> DTO
    public AppointmentResponse mapToResponse(Appointment a) {
        String patientName = null;
        if (a.getPatient().getUserProfile() != null) {
            patientName = a.getPatient().getUserProfile().getFullName();
        }
        if (patientName == null) {
            patientName = a.getPatient().getUsername();
        }

        String doctorName = null;
        if (a.getDoctor().getUser().getUserProfile() != null) {
            doctorName = a.getDoctor().getUser().getUserProfile().getFullName();
        }
        if (doctorName == null) {
            doctorName = a.getDoctor().getUser().getUsername();
        }

        return AppointmentResponse.builder()
                .appointmentId(a.getAppointmentId())
                .appointmentTime(a.getAppointmentTime())
                .status(a.getStatus())
                .reason(a.getReason())
                .patientId(a.getPatient().getUserId())
                .patientName(patientName)
                .doctorId(a.getDoctor().getDoctorId())
                .doctorName(doctorName)
                .specialtyName(a.getDoctor().getSpecialty().getName())
                .build();
    }
}
