package com.example.smart_healthcare.repository;

import com.example.smart_healthcare.model.PrescriptionDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PrescriptionDetailRepository extends JpaRepository<PrescriptionDetail, Long> {

    // Lấy chi tiết đơn thuốc kèm thông tin thuốc (CORE-07, CORE-08)
    @Query("""
        SELECT pd FROM PrescriptionDetail pd
        JOIN FETCH pd.medicine m
        WHERE pd.prescription.prescriptionId = :prescriptionId
    """)
    List<PrescriptionDetail> findByPrescriptionIdWithMedicine(
            @Param("prescriptionId") Long prescriptionId
    );
}