package com.example.smart_healthcare.service;

import com.example.smart_healthcare.dto.projection.DoctorVisitStatsProjection;
import com.example.smart_healthcare.dto.request.MedicineRequest;
import com.example.smart_healthcare.dto.response.AdminDashboardStatsResponse;
import com.example.smart_healthcare.dto.response.DoctorVisitStatsResponse;
import com.example.smart_healthcare.dto.response.PrescriptionDetailResponse;
import com.example.smart_healthcare.dto.response.PrescriptionResponse;
import com.example.smart_healthcare.enums.AppointmentStatus;
import com.example.smart_healthcare.enums.PrescriptionStatus;
import com.example.smart_healthcare.model.*;
import com.example.smart_healthcare.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final MedicineRepository medicineRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final PrescriptionDetailRepository prescriptionDetailRepository;
    private final AppointmentRepository appointmentRepository;

    // CORE-04: Thêm thuốc
    @Transactional
    public Medicine createMedicine(MedicineRequest request) {
        Medicine medicine = Medicine.builder()
                .name(request.getName())
                .description(request.getDescription())
                .stockQuantity(request.getStockQuantity())
                .unit(request.getUnit())
                .price(request.getPrice())
                .build();
        return medicineRepository.save(medicine);
    }

    // CORE-04: Cập nhật thuốc
    @Transactional
    public Medicine updateMedicine(Long id, MedicineRequest request) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Thuốc không tồn tại"));

        medicine.setName(request.getName());
        medicine.setDescription(request.getDescription());
        medicine.setStockQuantity(request.getStockQuantity());
        medicine.setUnit(request.getUnit());
        medicine.setPrice(request.getPrice());
        return medicineRepository.save(medicine);
    }

    // CORE-04: Xóa thuốc
    @Transactional
    public void deleteMedicine(Long id) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Thuốc không tồn tại"));
        medicine.setActive(false);
        medicineRepository.save(medicine);
    }

    // CORE-04: Xem danh sách thuốc
    public List<Medicine> getAllMedicines() {
        return medicineRepository.findAllActive();
    }

    // CORE-08: Lấy danh sách đơn chờ cấp phát
    public List<PrescriptionResponse> getPendingPrescriptions() {
        return prescriptionRepository
                .findByStatusWithDetails(PrescriptionStatus.WAITING_DISPENSE)
                .stream()
                .map(this::mapToPrescriptionResponse)
                .collect(Collectors.toList());
    }

    // Hướng mở rộng 4: thống kê admin bằng query trực tiếp từ database.
    public AdminDashboardStatsResponse getDashboardStats() {
        LocalDate firstDayOfMonth = LocalDate.now().withDayOfMonth(1);
        LocalDateTime from = firstDayOfMonth.atStartOfDay();
        LocalDateTime to = firstDayOfMonth.plusMonths(1).atStartOfDay();

        BigDecimal currentMonthRevenue = prescriptionRepository
                .calculateRevenueByPrescriptionStatusAndCreatedAtBetween(
                        PrescriptionStatus.DISPENSED,
                        from,
                        to
                );

        List<DoctorVisitStatsResponse> topDoctors = appointmentRepository
                .findTop5DoctorsByCompletedVisits()
                .stream()
                .map(this::mapToDoctorVisitStats)
                .toList();

        return AdminDashboardStatsResponse.builder()
                .bookedAppointments(appointmentRepository.countByStatus(AppointmentStatus.BOOKED))
                .completedAppointments(appointmentRepository.countByStatus(AppointmentStatus.COMPLETED))
                .cancelledAppointments(appointmentRepository.countByStatus(AppointmentStatus.CANCELLED))
                .pendingPrescriptions(prescriptionRepository.countByStatus(PrescriptionStatus.WAITING_DISPENSE))
                .currentMonthRevenue(currentMonthRevenue)
                .topDoctors(topDoctors)
                .build();
    }

    // CORE-08: Xác nhận cấp phát thuốc
    @Transactional
    public void dispensePrescription(Long prescriptionId) {

        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new RuntimeException("Đơn thuốc không tồn tại"));

        if (prescription.getStatus() != PrescriptionStatus.WAITING_DISPENSE) {
            throw new RuntimeException("Đơn thuốc không ở trạng thái chờ cấp phát");
        }

        // Lấy chi tiết đơn thuốc
        List<PrescriptionDetail> details = prescriptionDetailRepository
                .findByPrescriptionIdWithMedicine(prescriptionId);

        // Kiểm tra tồn kho từng loại thuốc (CORE-08)
        for (PrescriptionDetail detail : details) {
            Medicine medicine = detail.getMedicine();
            if (medicine.getStockQuantity() < detail.getQuantity()) {
                throw new RuntimeException(
                        "Thuốc '" + medicine.getName() + "' không đủ tồn kho. "
                                + "Cần: " + detail.getQuantity()
                                + " | Còn: " + medicine.getStockQuantity()
                );
            }
        }

        // Trừ tồn kho từng loại thuốc (CORE-08)
        for (PrescriptionDetail detail : details) {
            int updated = medicineRepository.decreaseStock(
                    detail.getMedicine().getMedicineId(),
                    detail.getQuantity()
            );
            if (updated == 0) {
                throw new RuntimeException(
                        "Lỗi khi trừ tồn kho thuốc: " + detail.getMedicine().getName()
                );
            }
        }

        // Cập nhật trạng thái đơn -> DISPENSED
        prescription.setStatus(PrescriptionStatus.DISPENSED);
        prescriptionRepository.save(prescription);
    }

    // Helper map
    private PrescriptionResponse mapToPrescriptionResponse(Prescription p) {
        List<PrescriptionDetail> details = prescriptionDetailRepository
                .findByPrescriptionIdWithMedicine(p.getPrescriptionId());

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

        Appointment appointment = p.getMedicalRecord().getAppointment();
        String patientName = appointment.getPatient().getUserProfile() != null
                ? appointment.getPatient().getUserProfile().getFullName()
                : appointment.getPatient().getUsername();
        String doctorName = appointment.getDoctor().getUser().getUserProfile() != null
                ? appointment.getDoctor().getUser().getUserProfile().getFullName()
                : appointment.getDoctor().getUser().getUsername();

        return PrescriptionResponse.builder()
                .prescriptionId(p.getPrescriptionId())
                .status(p.getStatus())
                .createdAt(p.getCreatedAt())
                .patientName(patientName)
                .doctorName(doctorName)
                .details(detailResponses)
                .build();
    }

    private DoctorVisitStatsResponse mapToDoctorVisitStats(DoctorVisitStatsProjection projection) {
        return DoctorVisitStatsResponse.builder()
                .doctorName(projection.getDoctorName())
                .completedVisits(projection.getCompletedVisits())
                .build();
    }

    public List<Specialty> searchSpecialty {
        
    }
}
