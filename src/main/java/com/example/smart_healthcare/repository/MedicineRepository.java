package com.example.smart_healthcare.repository;

import com.example.smart_healthcare.model.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    List<Medicine> findByNameContainingIgnoreCase(String name);

    @Query("SELECT m FROM Medicine m WHERE m.active IS NULL OR m.active = true")
    List<Medicine> findAllActive();

    @Query("SELECT m FROM Medicine m WHERE m.medicineId = :id AND (m.active IS NULL OR m.active = true)")
    Optional<Medicine> findActiveById(@Param("id") Long id);

    // Trừ tồn kho (CORE-08)
    @Modifying
    @Query("UPDATE Medicine m SET m.stockQuantity = m.stockQuantity - :qty WHERE m.medicineId = :id AND m.stockQuantity >= :qty")
    int decreaseStock(@Param("id") Long medicineId, @Param("qty") int quantity);
}
