package com.example.smart_healthcare.repository;

import com.example.smart_healthcare.model.MedicalTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MedicalTestRepository extends JpaRepository<MedicalTest, Long> {
}
