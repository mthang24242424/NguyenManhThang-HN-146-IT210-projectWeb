package com.example.smart_healthcare.enums;

public enum AppointmentStatus {
    BOOKED,           // Vừa đặt
    WAITING_PAYMENT,  // Chờ thanh toán (Hướng mở rộng 1)
    CONFIRMED,        // Đã xác nhận
    COMPLETED,        // Đã hoàn thành
    CANCELLED         // Đã hủy
}