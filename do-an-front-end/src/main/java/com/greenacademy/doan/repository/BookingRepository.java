package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Integer> {

    /**
     * Tìm các lịch đặt đang có (không bị hủy) cho một dịch vụ cụ thể vào một ngày cụ thể
     * mà có thời gian chồng chéo với khoảng thời gian mới.
     * Điều kiện chồng chéo: (start1 < end2) and (start2 < end1)
     */
    @Query("SELECT b FROM Booking b WHERE b.service.id = :serviceId " +
            "AND b.bookingDate = :bookingDate " +
            "AND b.status != 'cancelled' " +
            "AND b.startTime < :endTime AND b.endTime > :startTime")
    List<Booking> findConflictingBookings(
            @Param("serviceId") Integer serviceId,
            @Param("bookingDate") LocalDate bookingDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime
    );

/**
 * Tìm tất cả các lịch hẹn đã được xác nhận, sẽ diễn ra vào ngày mai,
 * và chưa có thông báo nhắc nhở (reminder) nào được tạo cho nó.
 */
    @Query(value = "SELECT * FROM bookings b WHERE b.status = 'confirmed' " +
            "AND b.booking_date = CURDATE() + INTERVAL 1 DAY " +
            "AND NOT EXISTS (SELECT 1 FROM notifications n WHERE n.booking_id = b.booking_id AND n.notification_type = 'reminder')",
            nativeQuery = true)
    List<Booking> findBookingsForTomorrowReminder();

    Page<Booking> findByCustomer_Profile_UsernameOrderByBookingDateDesc(String username, Pageable pageable);
    
    // Đếm lịch hẹn trong khoảng ngày
    long countByBookingDateBetween(LocalDate startDate, LocalDate endDate);
    
    // Lấy 10 lịch hẹn gần đây nhất
    @Query("SELECT b FROM Booking b ORDER BY b.bookingDate DESC")
    List<Booking> findTop10ByOrderByBookingDateDesc(Pageable pageable);

    // Lấy booking sắp tới gần nhất của khách hàng (không bị hủy, ngày >= hôm nay)
    @Query("SELECT b FROM Booking b WHERE b.customer.id = :customerId AND b.status != 'cancelled' AND b.bookingDate >= :today ORDER BY b.bookingDate ASC")
    List<Booking> findUpcomingBookingsByCustomer(@Param("customerId") Integer customerId, @Param("today") LocalDate today);
}