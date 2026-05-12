package com.example.smart_healthcare.repository;

import com.example.smart_healthcare.enums.PrescriptionStatus;
import com.example.smart_healthcare.model.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    // Lấy tất cả đơn chờ cấp phát (CORE-08)
    @Query("""
        SELECT p FROM Prescription p
        JOIN FETCH p.medicalRecord mr
        JOIN FETCH mr.appointment a
        JOIN FETCH a.patient pat
        JOIN FETCH a.doctor d
        JOIN FETCH d.user du
        WHERE p.status = :status
        ORDER BY p.createdAt ASC
    """)
    List<Prescription> findByStatusWithDetails(PrescriptionStatus status);

    Optional<Prescription> findFirstByMedicalRecordRecordIdOrderByCreatedAtAsc(Long recordId);

    long countByStatus(PrescriptionStatus status);

    @Query("""
        SELECT COALESCE(SUM(pd.quantity * m.price), 0)
        FROM PrescriptionDetail pd
        JOIN pd.prescription p
        JOIN pd.medicine m
        WHERE p.status = :status
        AND p.createdAt >= :from
        AND p.createdAt < :to
    """)
    BigDecimal calculateRevenueByPrescriptionStatusAndCreatedAtBetween(
            @Param("status") PrescriptionStatus status,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );
}
