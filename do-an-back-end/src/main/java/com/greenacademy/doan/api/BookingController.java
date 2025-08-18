package com.greenacademy.doan.api;

import com.greenacademy.doan.model.request.BookingRequest;
import com.greenacademy.doan.model.request.BookingUpdateRequest;
import com.greenacademy.doan.model.response.AvailableSlotsResponse;
import com.greenacademy.doan.model.response.BookingResponse;
import com.greenacademy.doan.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    /**
     * Endpoint cho phép admin xem tất cả các lịch hẹn.
     */
    @GetMapping
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Page<BookingResponse>> getAllBookings(Pageable pageable) {
        return ResponseEntity.ok(bookingService.getAllBookings(pageable));
    }

    /**
     * Endpoint cho phép người dùng đã đăng nhập tạo một lịch hẹn mới.
     */
    @PostMapping
    @PreAuthorize("hasAuthority('user')")
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingRequest request) {
        BookingResponse response = bookingService.createBooking(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Endpoint cho phép người dùng xem chi tiết một lịch hẹn của chính họ.
     * Admin cũng có thể xem được.
     */
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<BookingResponse> getBookingById(@PathVariable Integer id, Principal principal) {
        // Logic kiểm tra quyền sở hữu sẽ nằm trong service
        BookingResponse response = bookingService.getBookingById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint cho phép người dùng xem tất cả các lịch hẹn của mình.
     */
    @GetMapping("/my-bookings")
    @PreAuthorize("hasAuthority('user')")
    public ResponseEntity<Page<BookingResponse>> getMyBookings(Pageable pageable) {
        return ResponseEntity.ok(bookingService.getMyBookings(pageable));
    }

    @PutMapping("/{id}/confirm")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<BookingResponse> confirmBooking(@PathVariable Integer id) {
        return ResponseEntity.ok(bookingService.confirmBooking(id));
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<BookingResponse> completeBooking(@PathVariable Integer id) {
        return ResponseEntity.ok(bookingService.completeBooking(id));
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<BookingResponse> cancelBooking(@PathVariable Integer id) {
        return ResponseEntity.ok(bookingService.cancelBooking(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('admin', 'staff')")
    public ResponseEntity<BookingResponse> updateBooking(@PathVariable Integer id, @RequestBody BookingUpdateRequest request) {
        return ResponseEntity.ok(bookingService.updateBooking(id, request));
    }

    /**
     * Endpoint để lấy danh sách các slot trống hoặc đã đặt cho một nhân viên vào một ngày cụ thể.
     * Mở cho tất cả người dùng đã đăng nhập.
     */
//    @GetMapping("/available-slots")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<AvailableSlotsResponse> getAvailableSlots(
//            @RequestParam Integer staffId,
//            @RequestParam String bookingDate) {
//        LocalDate date = LocalDate.parse(bookingDate);
//        AvailableSlotsResponse response = bookingService.getAvailableSlots(staffId, date);
//        return ResponseEntity.ok(response);
//    }
}