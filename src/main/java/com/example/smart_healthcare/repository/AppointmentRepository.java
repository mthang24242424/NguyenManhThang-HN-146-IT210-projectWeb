package com.example.smart_healthcare.repository;

import com.example.smart_healthcare.dto.projection.DoctorVisitStatsProjection;
import com.example.smart_healthcare.enums.AppointmentStatus;
import com.example.smart_healthcare.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // Lấy lịch hẹn của bệnh nhân (CORE-07)
    @Query("""
        SELECT a FROM Appointment a
        JOIN FETCH a.doctor d
        JOIN FETCH d.user du
        JOIN FETCH d.specialty s
        WHERE a.patient.userId = :patientId
        ORDER BY a.appointmentTime DESC
    """)
    List<Appointment> findByPatientIdWithDetails(@Param("patientId") Long patientId);

    // Lấy lịch chờ khám của bác sĩ
    @Query("""
        SELECT a FROM Appointment a
        JOIN FETCH a.patient p
        WHERE a.doctor.doctorId = :doctorId
        AND a.status = :status
        ORDER BY a.appointmentTime ASC
    """)
    List<Appointment> findByDoctorIdAndStatus(
            @Param("doctorId") Long doctorId,
            @Param("status") AppointmentStatus status
    );

    // Kiểm tra slot đã bị đặt chưa (CORE-05)
    boolean existsByDoctorDoctorIdAndAppointmentTimeAndStatusNot(
            Long doctorId,
            LocalDateTime appointmentTime,
            AppointmentStatus status
    );

    long countByStatus(AppointmentStatus status);

    @Query(value = """
        SELECT COALESCE(up.full_name, u.username) AS doctorName,
               COUNT(a.appointment_id) AS completedVisits
        FROM appointments a
        JOIN doctors d ON a.doctor_id = d.doctor_id
        JOIN users u ON d.user_id = u.user_id
        LEFT JOIN user_profiles up ON u.user_id = up.user_id
        WHERE a.status = 'COMPLETED'
        GROUP BY d.doctor_id, up.full_name, u.username
        ORDER BY completedVisits DESC
        LIMIT 5
    """, nativeQuery = true)
    List<DoctorVisitStatsProjection> findTop5DoctorsByCompletedVisits();

    @Modifying
    @Query("""
        UPDATE Appointment a
        SET a.status = :cancelledStatus
        WHERE a.status = :bookedStatus
        AND a.appointmentTime < :now
    """)
    int cancelExpiredBookedAppointments(
            @Param("bookedStatus") AppointmentStatus bookedStatus,
            @Param("cancelledStatus") AppointmentStatus cancelledStatus,
            @Param("now") LocalDateTime now
    );

    // Lấy lịch hẹn theo bệnh nhân và trạng thái
    List<Appointment> findByPatientUserIdAndStatus(Long patientId, AppointmentStatus status);
}
