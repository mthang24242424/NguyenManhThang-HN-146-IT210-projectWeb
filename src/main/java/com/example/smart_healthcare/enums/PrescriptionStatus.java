package com.example.smart_healthcare.enums;

public enum PrescriptionStatus {
    PENDING,          // Chờ xử lý
    WAITING_DISPENSE, // Chờ cấp phát
    DISPENSED,        // Đã phát thuốc
    CANCELLED         // Đã hủy
}