package com.example.smart_healthcare.service;

import com.example.smart_healthcare.dto.request.MedicalRecordRequest;
import com.example.smart_healthcare.dto.request.PrescriptionDetailRequest;
import com.example.smart_healthcare.dto.response.MedicalRecordResponse;
import com.example.smart_healthcare.dto.response.PrescriptionDetailResponse;
import com.example.smart_healthcare.dto.response.MedicalTestResponse;
import com.example.smart_healthcare.enums.AppointmentStatus;
import com.example.smart_healthcare.enums.PrescriptionStatus;
import com.example.smart_healthcare.model.*;
import com.example.smart_healthcare.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionDetailRepository prescriptionDetailRepository;
    private final MedicineRepository medicineRepository;
    private final TestTypeRepository testTypeRepository;
    private final DoctorRepository doctorRepository;
    private final MedicalTestRepository medicalTestRepository;

    // CORE-06: Lưu kết quả khám - Transaction đảm bảo toàn vẹn dữ liệu
    @Transactional
    public MedicalRecordResponse saveMedicalRecord(MedicalRecordRequest request, Long doctorUserId) {

        // 1. Lấy Appointment, kiểm tra trạng thái
        Appointment appointment = appointmentRepository
                .findById(request.getAppointmentId())
                .orElseThrow(() -> new RuntimeException("Lịch hẹn không tồn tại"));

        if (!appointment.getDoctor().getUser().getUserId().equals(doctorUserId)) {
            throw new RuntimeException("Bạn không có quyền khám lịch hẹn này");
        }

        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new RuntimeException("Lịch hẹn không ở trạng thái chờ khám");
        }

        // 2. Tạo MedicalRecord
        MedicalRecord record = MedicalRecord.builder()
                .appointment(appointment)
                .diagnosis(request.getDiagnosis())
                .notes(request.getNotes())
                .build();
        record = medicalRecordRepository.save(record);

        // 3. Tạo Prescription
        Prescription prescription = Prescription.builder()
                .medicalRecord(record)
                .status(PrescriptionStatus.WAITING_DISPENSE)
                .build();
        prescription = prescriptionRepository.save(prescription);

        // 4. Tạo PrescriptionDetails
        List<PrescriptionDetailRequest> validMedicines = request.getMedicines() == null
                ? List.of()
                : request.getMedicines().stream()
                .filter(item -> item != null
                        && item.getMedicineId() != null
                        && item.getQuantity() != null
                        && item.getDosage() != null
                        && !item.getDosage().isBlank())
                .toList();

        if (validMedicines.isEmpty()) {
            throw new RuntimeException("Đơn thuốc phải có ít nhất 1 loại thuốc");
        }

        Set<Long> medicineIds = new HashSet<>();
        boolean hasDuplicateMedicine = validMedicines.stream()
                .map(PrescriptionDetailRequest::getMedicineId)
                .anyMatch(id -> !medicineIds.add(id));
        if (hasDuplicateMedicine) {
            throw new RuntimeException("Không được kê trùng thuốc trong cùng một đơn");
        }

        List<PrescriptionDetail> details = new ArrayList<>();
        for (var item : validMedicines) {
            Medicine medicine = medicineRepository.findActiveById(item.getMedicineId())
                    .orElseThrow(() -> new RuntimeException(
                            "Thuốc không tồn tại: ID " + item.getMedicineId()));

            PrescriptionDetail detail = PrescriptionDetail.builder()
                    .prescription(prescription)
                    .medicine(medicine)
                    .quantity(item.getQuantity())
                    .dosage(item.getDosage())
                    .build();
            details.add(detail);
        }
        prescriptionDetailRepository.saveAll(details);

        // 5. Tạo MedicalTests nếu có
        if (request.getTestTypeIds() != null && !request.getTestTypeIds().isEmpty()) {
            List<MedicalTest> tests = new ArrayList<>();
            for (Long testTypeId : request.getTestTypeIds()) {
                TestType testType = testTypeRepository.findById(testTypeId)
                        .orElseThrow(() -> new RuntimeException(
                                "Loại xét nghiệm không tồn tại: ID " + testTypeId));

                MedicalTest test = MedicalTest.builder()
                        .medicalRecord(record)
                        .testType(testType)
                        .build();
                tests.add(test);
            }
            medicalTestRepository.saveAll(tests);
        }

        // 6. Cập nhật trạng thái Appointment -> COMPLETED
        // (nếu có Transaction lỗi ở bước nào, Rollback toàn bộ - CORE-06)
        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);

        return mapToMedicalRecordResponse(record, details);
    }

    public void validateDoctorCanExamine(Long appointmentId, Long doctorUserId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Lịch hẹn không tồn tại"));

        if (!appointment.getDoctor().getUser().getUserId().equals(doctorUserId)) {
            throw new RuntimeException("Bạn không có quyền khám lịch hẹn này");
        }

        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new RuntimeException("Lịch hẹn không ở trạng thái chờ khám");
        }
    }

    public com.example.smart_healthcare.dto.response.AppointmentResponse
    getAppointmentForExamination(Long appointmentId, Long doctorUserId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Lịch hẹn không tồn tại"));

        if (!appointment.getDoctor().getUser().getUserId().equals(doctorUserId)) {
            throw new RuntimeException("Bạn không có quyền khám lịch hẹn này");
        }

        return com.example.smart_healthcare.dto.response.AppointmentResponse.builder()
                .appointmentId(appointment.getAppointmentId())
                .appointmentTime(appointment.getAppointmentTime())
                .status(appointment.getStatus())
                .reason(appointment.getReason())
                .patientId(appointment.getPatient().getUserId())
                .patientName(appointment.getPatient().getUserProfile() != null
                        ? appointment.getPatient().getUserProfile().getFullName()
                        : appointment.getPatient().getUsername())
                .doctorId(appointment.getDoctor().getDoctorId())
                .doctorName(appointment.getDoctor().getUser().getUserProfile() != null
                        ? appointment.getDoctor().getUser().getUserProfile().getFullName()
                        : appointment.getDoctor().getUser().getUsername())
                .specialtyName(appointment.getDoctor().getSpecialty().getName())
                .build();
    }

    // Lấy danh sách bệnh nhân chờ khám theo doctorId
    public List<com.example.smart_healthcare.dto.response.AppointmentResponse>
    getWaitingPatients(Long userId) {

        Doctor doctor = doctorRepository.findByUserUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin bác sĩ"));

        return appointmentRepository
                .findByDoctorIdAndStatus(doctor.getDoctorId(), AppointmentStatus.BOOKED)
                .stream()
                .map(a -> com.example.smart_healthcare.dto.response.AppointmentResponse.builder()
                        .appointmentId(a.getAppointmentId())
                        .appointmentTime(a.getAppointmentTime())
                        .status(a.getStatus())
                        .reason(a.getReason())
                        .patientId(a.getPatient().getUserId())
                        .patientName(a.getPatient().getUserProfile() != null
                                ? a.getPatient().getUserProfile().getFullName()
                                : a.getPatient().getUsername())
                        .doctorId(doctor.getDoctorId())
                        .doctorName(doctor.getUser().getUserProfile() != null
                                ? doctor.getUser().getUserProfile().getFullName()
                                : doctor.getUser().getUsername())
                        .specialtyName(doctor.getSpecialty().getName())
                        .build())
                .collect(Collectors.toList());
    }

    // Helper map
    private MedicalRecordResponse mapToMedicalRecordResponse(
            MedicalRecord record, List<PrescriptionDetail> details) {

        List<PrescriptionDetailResponse> detailResponses = details.stream()
                .map(d -> PrescriptionDetailResponse.builder()
                        .detailId(d.getDetailId())
                        .medicineId(d.getMedicine().getMedicineId())
                        .medicineName(d.getMedicine().getName())
                        .unit(d.getMedicine().getUnit())
                        .quantity(d.getQuantity())
                        .dosage(d.getDosage())
                        .price(d.getMedicine().getPrice())
                        .build())
                .collect(Collectors.toList());

        Appointment a = record.getAppointment();
        String doctorName = a.getDoctor().getUser().getUserProfile() != null
                ? a.getDoctor().getUser().getUserProfile().getFullName()
                : a.getDoctor().getUser().getUsername();

        return MedicalRecordResponse.builder()
                .recordId(record.getRecordId())
                .appointmentId(a.getAppointmentId())
                .appointmentTime(a.getAppointmentTime())
                .doctorName(doctorName)
                .specialtyName(a.getDoctor().getSpecialty().getName())
                .diagnosis(record.getDiagnosis())
                .notes(record.getNotes())
                .createdAt(record.getCreatedAt())
                .medicines(detailResponses)
                .build();
    }
}
