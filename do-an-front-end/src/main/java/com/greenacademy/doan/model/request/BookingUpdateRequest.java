package com.greenacademy.doan.model.request;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class BookingUpdateRequest {
    private LocalDate bookingDate;
    private LocalTime startTime;
    private String note;
    private String status; // Thêm trường status để admin có thể cập nhật
} 