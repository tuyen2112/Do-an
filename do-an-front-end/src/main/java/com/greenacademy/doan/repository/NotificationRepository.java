
package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    // Đếm số thông báo đã đọc/chưa đọc
    long countByIsRead(Boolean isRead);

    // Đếm số thông báo theo loại (enum NotificationType)
    long countByNotificationType(Notification.NotificationType notificationType);

    // Đếm số thông báo theo khoảng thời gian
    long countByCreatedAtBetween(java.time.LocalDateTime start, java.time.LocalDateTime end);
    /**
     * Tìm kiếm thông báo theo từ khóa searchText (title, message, recipientName, recipientEmail), kèm các bộ lọc khác.
     */
    @Query("SELECT n FROM Notification n WHERE " +
           "((:searchText IS NULL) OR (" +
           "LOWER(n.customer.profile.email) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
           "n.message LIKE CONCAT('%', :searchText, '%') OR " +
           "LOWER(n.customer.profile.fullName) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
           "LOWER(n.customer.profile.username) LIKE LOWER(CONCAT('%', :searchText, '%')))) AND " +
           "(:type IS NULL OR n.notificationType = :type) AND " +
           "(:read IS NULL OR n.isRead = :read) " +
           "ORDER BY n.createdAt DESC")
    Page<Notification> searchNotifications(
            @Param("searchText") String searchText,
            @Param("type") String type,
            @Param("read") Boolean read,
            Pageable pageable
    );

    /**
     * Tìm kiếm và phân trang tất cả thông báo của một người dùng dựa trên username.
     * Sắp xếp theo thời gian tạo mới nhất lên đầu.
     */
    Page<Notification> findByCustomer_Profile_UsernameOrderByCreatedAtDesc(String username, Pageable pageable);

    /**
     * Đếm số lượng thông báo CHƯA ĐỌC của một người dùng.
     */
    long countByCustomer_Profile_UsernameAndIsReadFalse(String username);

    /**
     * Đánh dấu tất cả thông báo của một người dùng là đã đọc.
     * Sử dụng câu lệnh UPDATE tùy chỉnh để tăng hiệu năng, tránh việc phải tải tất cả entity lên.
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.customer.id = :customerId AND n.isRead = false")
    void markAllAsReadByCustomerId(@Param("customerId") Integer customerId);

    // --- ADMIN METHODS ---
    
    /**
     * Lấy tất cả thông báo với lọc
     */
    Page<Notification> findByCustomer_Profile_UsernameContainingAndNotificationTypeContainingAndIsReadOrderByCreatedAtDesc(
            String recipient, String notificationType, Boolean isRead, Pageable pageable);

    Page<Notification> findByCustomer_Profile_UsernameContainingAndNotificationTypeContainingOrderByCreatedAtDesc(
            String recipient, String notificationType, Pageable pageable);

    Page<Notification> findByCustomer_Profile_UsernameContainingAndIsReadOrderByCreatedAtDesc(
            String recipient, Boolean isRead, Pageable pageable);

    Page<Notification> findByNotificationTypeContainingAndIsReadOrderByCreatedAtDesc(
            String notificationType, Boolean isRead, Pageable pageable);

    Page<Notification> findByCustomer_Profile_UsernameContainingOrderByCreatedAtDesc(
            String recipient, Pageable pageable);

    Page<Notification> findByNotificationTypeContainingOrderByCreatedAtDesc(String notificationType, Pageable pageable);

    Page<Notification> findByIsReadOrderByCreatedAtDesc(Boolean isRead, Pageable pageable);

    Page<Notification> findAllByOrderByCreatedAtDesc(Pageable pageable);

    /**
     * Thống kê
     */
    long countByIsRead(Boolean isRead);
    long countByNotificationType(Notification.NotificationType notificationType);
    
    /**
     * Đếm thông báo theo khoảng thời gian
     */
    long countByCreatedAtBetween(java.time.LocalDateTime start, java.time.LocalDateTime end);
}