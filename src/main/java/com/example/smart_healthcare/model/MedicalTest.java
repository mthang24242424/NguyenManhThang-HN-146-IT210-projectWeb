package com.example.smart_healthcare.model;

import com.example.smart_healthcare.enums.TestStatus;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "medical_tests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalTest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "test_id")
    private Long testId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "record_id", nullable = false)
    private MedicalRecord medicalRecord;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_type_id", nullable = false)
    private TestType testType;

    @Column(columnDefinition = "TEXT")
    private String result;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TestStatus status;

    @PrePersist
    public void prePersist() {
        if (this.status == null) {
            this.status = TestStatus.ORDERED;
        }
    }
}