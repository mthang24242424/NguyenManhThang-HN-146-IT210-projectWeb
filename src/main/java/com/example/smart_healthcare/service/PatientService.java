package com.example.smart_healthcare.service;

import com.example.smart_healthcare.dto.response.MedicalRecordResponse;
import com.example.smart_healthcare.dto.response.PrescriptionDetailResponse;
import com.example.smart_healthcare.dto.response.MedicalTestResponse;
import com.example.smart_healthcare.model.*;
import com.example.smart_healthcare.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final PrescriptionDetailRepository prescriptionDetailRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final SpecialtyRepository specialtyRepository;
    private final DoctorRepository doctorRepository;

    // CORE-07: Xem lịch sử bệnh án đầy đủ
    public List<MedicalRecordResponse> getMedicalHistory(Long patientId) {
        List<MedicalRecord> records = medicalRecordRepository
                .findFullRecordsByPatientId(patientId);

        return records.stream()
                .map(this::mapToFullResponse)
                .collect(Collectors.toList());
    }

    // Lấy danh sách chuyên khoa để đặt lịch (CORE-05)
    public List<Specialty> getAllSpecialties() {
        return specialtyRepository.findAll();
    }

    // Lấy danh sách bác sĩ theo chuyên khoa (CORE-05)
    public List<Doctor> getDoctorsBySpecialty(Long specialtyId) {
        return doctorRepository.findBySpecialtyId(specialtyId);
    }

    // Lấy tất cả bác sĩ để form đặt lịch hiển thị đầy đủ khi chưa chọn chuyên khoa
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    public Doctor getDoctorById(Long doctorId) {
        return doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Bác sĩ không tồn tại"));
    }

    // Helper: Map MedicalRecord -> Response đầy đủ (CORE-07)
    private MedicalRecordResponse mapToFullResponse(MedicalRecord record) {
        Appointment appointment = record.getAppointment();

        String doctorName = appointment.getDoctor().getUser().getUserProfile() != null
                ? appointment.getDoctor().getUser().getUserProfile().getFullName()
                : appointment.getDoctor().getUser().getUsername();

        // Lấy chi tiết đơn thuốc từ prescription đầu tiên
        List<PrescriptionDetailResponse> medicineResponses = Collections.emptyList();
        Long prescriptionId = prescriptionRepository
                .findFirstByMedicalRecordRecordIdOrderByCreatedAtAsc(record.getRecordId())
                .map(Prescription::getPrescriptionId)
                .orElse(null);

        if (prescriptionId != null) {
            medicineResponses = prescriptionDetailRepository
                    .findByPrescriptionIdWithMedicine(prescriptionId)
                    .stream()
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
        }

        // Lấy danh sách xét nghiệm
        List<MedicalTestResponse> testResponses = Collections.emptyList();
        if (record.getMedicalTests() != null && !record.getMedicalTests().isEmpty()) {
            testResponses = record.getMedicalTests().stream()
                    .map(t -> MedicalTestResponse.builder()
                            .testId(t.getTestId())
                            .testTypeName(t.getTestType().getName())
                            .result(t.getResult())
                            .status(t.getStatus())
                            .build())
                    .collect(Collectors.toList());
        }

        return MedicalRecordResponse.builder()
                .recordId(record.getRecordId())
                .appointmentId(appointment.getAppointmentId())
                .appointmentTime(appointment.getAppointmentTime())
                .doctorName(doctorName)
                .specialtyName(appointment.getDoctor().getSpecialty().getName())
                .diagnosis(record.getDiagnosis())
                .notes(record.getNotes())
                .createdAt(record.getCreatedAt())
                .medicines(medicineResponses)
                .tests(testResponses)
                .build();
    }
}
