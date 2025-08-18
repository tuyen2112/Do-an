package com.greenacademy.doan.service;

import com.greenacademy.doan.model.request.BookingRequest;
import com.greenacademy.doan.model.request.BookingUpdateRequest;
import com.greenacademy.doan.model.response.BookingResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BookingService {

    /**
     * Lấy danh sách tất cả các lịch hẹn (admin only).
     */
    Page<BookingResponse> getAllBookings(Pageable pageable);

    /**
     * Tạo một lịch hẹn mới sau khi kiểm tra các điều kiện hợp lệ.
     */
    BookingResponse createBooking(BookingRequest request);

    /**
     * Lấy chi tiết một lịch hẹn theo ID (có kiểm tra quyền).
     */
    BookingResponse getBookingById(Integer id);

    /**
     * Lấy danh sách lịch hẹn của người dùng đang đăng nhập (có phân trang).
     * SỬA LỖI: Đảm bảo kiểu trả về ở đây là Page<BookingResponse>.
     */
    Page<BookingResponse> getMyBookings(Pageable pageable);

    BookingResponse confirmBooking(Integer bookingId);
    BookingResponse completeBooking(Integer bookingId);
    BookingResponse cancelBooking(Integer bookingId);
    BookingResponse updateBooking(Integer bookingId, BookingUpdateRequest request);
}