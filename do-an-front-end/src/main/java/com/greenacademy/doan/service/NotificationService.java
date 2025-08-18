package com.greenacademy.doan.service;

import com.greenacademy.doan.domain.Booking;
import com.greenacademy.doan.domain.Order;
import com.greenacademy.doan.model.response.NotificationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
// import java.util.Map; // Removed unused import

public interface NotificationService {
    java.util.Map<String, Object> getNotificationStats();

    // --- Các phương thức TẠO thông báo ---
    void createOrderCompletionNotification(Order order);
    void createOrderCancellationNotification(Order order);
    // void createBookingConfirmationNotification(Booking booking); // Removed unused method
    // void createBookingReminderNotification(Booking booking); // Removed unused method

    // --- CÁC PHƯƠNG THỨC QUẢN LÝ THÔNG BÁO (BỔ SUNG) ---
    Page<NotificationResponse> getMyNotifications(Pageable pageable);
    long getUnreadNotificationCount();
    void markNotificationAsRead(Integer id);
    void markAllNotificationsAsRead();

    // --- CÁC PHƯƠNG THỨC QUẢN TRỊ (ADMIN) ---
    /**
     * Lấy danh sách thông báo cho admin, hỗ trợ tìm kiếm theo từ khóa searchText (tiêu đề, nội dung, người nhận, email).
     */
    Page<NotificationResponse> getAllNotifications(Pageable pageable, String recipient, String type, Boolean read, String searchText);
    NotificationResponse getNotificationById(Integer id);
    int broadcastNotification(String title, String message, String type);
    // NotificationResponse sendNotificationToUser(Integer userId, String title, String message, String type); // Removed unused method
    void deleteNotification(Integer id);
    // Map<String, Object> getNotificationStats(); // Removed unused statistics method

    // --- Gửi thông báo cho nhiều customer ---
    int sendNotificationToCustomers(List<Integer> customerIds, String title, String message, String type);
}