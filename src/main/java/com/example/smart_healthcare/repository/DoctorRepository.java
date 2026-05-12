package com.example.smart_healthcare.repository;

import com.example.smart_healthcare.model.Doctor;
import com.example.smart_healthcare.model.Specialty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByUserUserId(Long userId);

    List<Doctor> findBySpecialty(Specialty specialty);

    // Lấy danh sách bác sĩ theo specialtyId
    @Query("SELECT d FROM Doctor d JOIN FETCH d.user u JOIN FETCH d.specialty s WHERE s.specialtyId = :specialtyId")
    List<Doctor> findBySpecialtyId(@Param("specialtyId") Long specialtyId);
}