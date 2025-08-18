package com.greenacademy.doan.model.request;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class BookingRequest {
    private Integer customerId;
    private Integer serviceId;
    private Integer staffId;
    private LocalDate bookingDate;
    private LocalTime startTime;
    private String note;
}