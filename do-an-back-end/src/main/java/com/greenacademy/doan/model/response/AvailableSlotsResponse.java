package com.greenacademy.doan.model.response;

import lombok.Data;

import java.time.LocalTime;
import java.util.List;

@Data
public class AvailableSlotsResponse {
    private List<LocalTime> bookedSlots;
    private List<LocalTime> availableSlots;
}