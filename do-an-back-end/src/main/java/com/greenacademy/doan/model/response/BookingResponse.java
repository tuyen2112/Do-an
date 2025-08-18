package com.greenacademy.doan.model.response;

import com.greenacademy.doan.domain.Booking;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.Instant;

@Data
public class BookingResponse {
    private Integer bookingId;
    private Integer customerId;
    private String customerName;
    private Integer serviceId;
    private String serviceName;
    private Integer staffId;
    private LocalDate bookingDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String status;
    private String note;
    private String staffName;
    private Instant createdAt;
    private Instant updatedAt;

    public static BookingResponse fromEntity(Booking booking) {
        BookingResponse res = new BookingResponse();
        res.setBookingId(booking.getId());
        res.setCustomerId(booking.getCustomer().getId());
        res.setCustomerName(booking.getCustomer().getProfile().getFullName());
        res.setServiceId(booking.getService().getId());
        res.setServiceName(booking.getService().getServiceName());
        res.setBookingDate(booking.getBookingDate());
        res.setStartTime(booking.getStartTime());
        res.setEndTime(booking.getEndTime());
        res.setStaffId(booking.getStaff().getId());
        res.setStatus(booking.getStatus().toString());
        res.setNote(booking.getNote());
        // Lấy tên nhân viên phục vụ nếu có
        if (booking.getStaff() != null && booking.getStaff().getProfile() != null) {
            res.setStaffName(booking.getStaff().getProfile().getFullName());
        } else {
            res.setStaffName(null);
        }
        res.setCreatedAt(booking.getCreatedAt());
        res.setUpdatedAt(booking.getUpdatedAt());
        return res;
    }
}