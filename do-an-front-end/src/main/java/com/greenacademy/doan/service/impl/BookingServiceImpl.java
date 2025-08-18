package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.domain.*;
import com.greenacademy.doan.exception.ResourceNotFoundException;
import com.greenacademy.doan.model.request.BookingRequest;
import com.greenacademy.doan.model.request.BookingUpdateRequest;
import com.greenacademy.doan.model.response.BookingResponse;
import com.greenacademy.doan.repository.BookingRepository;
import com.greenacademy.doan.repository.CustomerRepository;
import com.greenacademy.doan.repository.ServiceRepository;
import com.greenacademy.doan.repository.StaffRepository;
import com.greenacademy.doan.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final ServiceRepository serviceRepository;
    private final StaffRepository staffRepository;

    @Override
    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        // CẢI TIẾN BẢO MẬT: Lấy customer từ người dùng đang đăng nhập, không lấy từ request.
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Customer customer = customerRepository.findByProfileUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer account not found for the logged-in user."));

        com.greenacademy.doan.domain.Service service = serviceRepository.findById(request.getServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + request.getServiceId()));

        Staff staff = staffRepository.findById(request.getStaffId())
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + request.getStaffId()));

        LocalTime startTime = request.getStartTime();
        LocalTime endTime = startTime.plusMinutes(service.getDuration());

        // SỬA LỖI LOGIC: Kiểm tra trùng lịch của NHÂN VIÊN, không phải của dịch vụ.
        List<Booking> conflictingBookings = bookingRepository.findConflictingBookings(
                staff.getId(), // Truyền vào staffId
                request.getBookingDate(),
                startTime,
                endTime
        );

        if (!conflictingBookings.isEmpty()) {
            throw new IllegalStateException("The selected time slot for this staff is already booked. Please choose another time.");
        }

        Booking newBooking = new Booking();
        newBooking.setCustomer(customer);
        newBooking.setService(service);
        newBooking.setStaff(staff);
        newBooking.setBookingDate(request.getBookingDate());
        newBooking.setStartTime(startTime);
        newBooking.setEndTime(endTime);
        newBooking.setNote(request.getNote());

        // SỬA LỖI CHÍNH: Gán trạng thái bằng enum để đảm bảo type safety
        newBooking.setStatus(Booking.BookingStatus.pending);

        Booking savedBooking = bookingRepository.save(newBooking);

        // Cân nhắc gọi NotificationService ở đây để thông báo cho admin/staff có lịch hẹn mới

        return BookingResponse.fromEntity(savedBooking);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse getBookingById(Integer id) {
        Profile currentUser = (Profile) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        if (!booking.getCustomer().getProfile().getUsername().equals(currentUser.getUsername()) &&
                !currentUser.getRole().equals(Profile.Role.admin)) {
            throw new AccessDeniedException("You do not have permission to view this booking.");
        }

        return BookingResponse.fromEntity(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookingResponse> getMyBookings(Pageable pageable) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return bookingRepository.findByCustomer_Profile_UsernameOrderByBookingDateDesc(username, pageable)
                .map(BookingResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookingResponse> getAllBookings(Pageable pageable) {
        return bookingRepository.findAll(pageable)
                .map(BookingResponse::fromEntity);
    }

    @Override
    @Transactional
    public BookingResponse confirmBooking(Integer bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));
        booking.setStatus(Booking.BookingStatus.confirmed);
        Booking saved = bookingRepository.save(booking);
        return BookingResponse.fromEntity(saved);
    }

    @Override
    @Transactional
    public BookingResponse completeBooking(Integer bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));
        booking.setStatus(Booking.BookingStatus.completed);
        Booking saved = bookingRepository.save(booking);
        return BookingResponse.fromEntity(saved);
    }

    @Override
    @Transactional
    public BookingResponse cancelBooking(Integer bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));
        booking.setStatus(Booking.BookingStatus.cancelled);
        Booking saved = bookingRepository.save(booking);
        return BookingResponse.fromEntity(saved);
    }

    @Override
    @Transactional
    public BookingResponse updateBooking(Integer bookingId, BookingUpdateRequest request) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));
        
        // Không cho phép cập nhật nếu đã completed/cancelled
        if (booking.getStatus() == Booking.BookingStatus.completed || booking.getStatus() == Booking.BookingStatus.cancelled) {
            throw new IllegalStateException("Không thể cập nhật lịch hẹn đã hoàn thành hoặc đã hủy");
        }

        // Kiểm tra thời gian cập nhật (trước 3 ngày)
        if (booking.getBookingDate().minusDays(3).isBefore(java.time.LocalDate.now())) {
            throw new IllegalStateException("Chỉ có thể cập nhật lịch hẹn trước 3 ngày so với ngày hẹn");
        }

        // Cập nhật các trường
        if (request.getBookingDate() != null) {
            booking.setBookingDate(request.getBookingDate());
        }
        if (request.getStartTime() != null) {
            booking.setStartTime(request.getStartTime());
            // Tự động tính endTime dựa trên duration của service
            booking.setEndTime(request.getStartTime().plusMinutes(booking.getService().getDuration()));
        }
        if (request.getNote() != null) {
            booking.setNote(request.getNote());
        }
        
        // Cập nhật trạng thái nếu có (chỉ admin mới có thể)
        if (request.getStatus() != null) {
            try {
                Booking.BookingStatus newStatus = Booking.BookingStatus.valueOf(request.getStatus().toLowerCase());
                booking.setStatus(newStatus);
            } catch (IllegalArgumentException e) {
                throw new IllegalStateException("Trạng thái không hợp lệ: " + request.getStatus());
            }
        }

        booking.setUpdatedAt(java.time.Instant.now());
        Booking saved = bookingRepository.save(booking);
        return BookingResponse.fromEntity(saved);
    }
}