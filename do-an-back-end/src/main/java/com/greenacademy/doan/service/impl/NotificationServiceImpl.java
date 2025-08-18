package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.domain.*;
import com.greenacademy.doan.exception.ResourceNotFoundException;
import com.greenacademy.doan.model.response.NotificationResponse;
import com.greenacademy.doan.repository.CustomerRepository;
import com.greenacademy.doan.repository.NotificationRepository;
import com.greenacademy.doan.service.EmailService;
import com.greenacademy.doan.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    @Override
    @Transactional(readOnly = true)
    public java.util.Map<String, Object> getNotificationStats() {
        try {
            long totalNotifications = notificationRepository.count();
            long readNotifications = notificationRepository.countByIsRead(true);
            long unreadNotifications = notificationRepository.countByIsRead(false);

            // Thống kê thông báo hôm nay
            java.time.LocalDate today = java.time.LocalDate.now();
            long todayNotifications = notificationRepository.countByCreatedAtBetween(
                    today.atStartOfDay(),
                    today.atTime(23, 59, 59)
            );

            // Tổng số khách hàng
            long totalCustomers = customerRepository.countCustomerProfiles();

            // Thống kê theo loại thông báo
            long orderStatusNotifications = notificationRepository.countByNotificationType(Notification.NotificationType.order_status);
            long bookingStatusNotifications = notificationRepository.countByNotificationType(Notification.NotificationType.booking_status);
            long reminderNotifications = notificationRepository.countByNotificationType(Notification.NotificationType.reminder);
            long promotionNotifications = notificationRepository.countByNotificationType(Notification.NotificationType.promotion);

            return java.util.Map.of(
                    "totalNotifications", totalNotifications,
                    "readNotifications", readNotifications,
                    "unreadNotifications", unreadNotifications,
                    "todayNotifications", todayNotifications,
                    "totalCustomers", totalCustomers,
                    "readRate", totalNotifications > 0 ? (double) readNotifications / totalNotifications * 100 : 0,
                    "orderStatusNotifications", orderStatusNotifications,
                    "bookingStatusNotifications", bookingStatusNotifications,
                    "reminderNotifications", reminderNotifications,
                    "promotionNotifications", promotionNotifications
            );
        } catch (Exception e) {
            // Trả về dữ liệu mặc định nếu có lỗi
            return java.util.Map.of(
                    "totalNotifications", 0L,
                    "readNotifications", 0L,
                    "unreadNotifications", 0L,
                    "todayNotifications", 0L,
                    "totalCustomers", 0L,
                    "readRate", 0.0,
                    "orderStatusNotifications", 0L,
                    "bookingStatusNotifications", 0L,
                    "reminderNotifications", 0L,
                    "promotionNotifications", 0L
            );
        }
    }

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;
    private final CustomerRepository customerRepository;

    @Override
    @Transactional
    public void createOrderCompletionNotification(Order order) {
        Customer customer = order.getCustomer();
        String message = String.format("Đơn hàng #%d của bạn đã hoàn tất! Cảm ơn bạn đã tin tưởng.", order.getOrderId());

        createAndSaveNotification(customer, message, order, null, Notification.NotificationType.order_status);

        // Gửi email thông báo
        String emailSubject = "Xác nhận hoàn tất đơn hàng #" + order.getOrderId();
        String emailContent = String.format(
                "<p>Kính gửi %s,</p>" +
                        "<p>Đơn hàng #%d trị giá %,.0f VND của bạn đã được hoàn tất thành công.</p>" +
                        "<p>Cảm ơn bạn đã mua sắm!</p>",
                customer.getProfile().getFullName(),
                order.getOrderId(),
                order.getTotalAmount()
        );
        emailService.sendHtmlEmail(customer.getProfile(), emailSubject, emailContent);
    }

    @Override
    @Transactional
    public void createOrderCancellationNotification(Order order) {
        Customer customer = order.getCustomer();
        String message = String.format("Đơn hàng #%d của bạn đã được hủy.", order.getOrderId());
        createAndSaveNotification(customer, message, order, null, Notification.NotificationType.order_status);

        // HOÀN THIỆN: Bổ sung logic gửi email thông báo hủy đơn
        String emailSubject = "Thông báo hủy đơn hàng #" + order.getOrderId();
        String emailContent = String.format(
                "<p>Kính gửi %s,</p>" +
                        "<p>Chúng tôi rất tiếc phải thông báo đơn hàng #%d của bạn đã được hủy theo yêu cầu.</p>",
                customer.getProfile().getFullName(),
                order.getOrderId()
        );
        emailService.sendHtmlEmail(customer.getProfile(), emailSubject, emailContent);
    }


    @Override
    @Transactional
    public Page<NotificationResponse> getMyNotifications(Pageable pageable) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return notificationRepository.findByCustomer_Profile_UsernameOrderByCreatedAtDesc(username, pageable)
                .map(NotificationResponse::fromEntity);
    }

    @Override
    @Transactional
    public void markNotificationAsRead(Integer notificationId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));

        // Đảm bảo người dùng chỉ có thể đánh dấu thông báo của chính mình
        if (!notification.getCustomer().getProfile().getUsername().equals(username)) {
            throw new AccessDeniedException("You do not have permission to modify this notification.");
        }

        notification.setIsRead(true);
        // Transactional sẽ tự động lưu thay đổi
    }

    @Override
    @Transactional
    public void markAllNotificationsAsRead() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Customer customer = customerRepository.findByProfileUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        notificationRepository.markAllAsReadByCustomerId(customer.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadNotificationCount() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return notificationRepository.countByCustomer_Profile_UsernameAndIsReadFalse(username);
    }

    /**
     * Phương thức helper private để tránh lặp code.
     */
    private void createAndSaveNotification(Customer customer, String message, Order order, Booking booking, Notification.NotificationType type) {
        Notification notification = new Notification();
        notification.setCustomer(customer);
        // Đối với notification tự động, sử dụng message làm title
        String fullMessage = message;
        notification.setMessage(fullMessage);
        notification.setOrder(order);
        notification.setBooking(booking);
        notification.setNotificationType(type);
        notificationRepository.save(notification);
    }

    // --- ADMIN METHODS ---

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationResponse> getAllNotifications(Pageable pageable, String recipient, String type, Boolean read, String searchText) {
        // Nếu có searchText thì ưu tiên tìm kiếm theo từ khóa (đa trường)
        if (searchText != null && !searchText.trim().isEmpty()) {
            return notificationRepository.searchNotifications(searchText, type, read, pageable)
                    .map(NotificationResponse::fromEntity);
        }
        // ...existing code for other filters (không có searchText)...
        if (recipient != null && type != null && read != null) {
            return notificationRepository
                    .findByCustomer_Profile_UsernameContainingAndNotificationTypeContainingAndIsReadOrderByCreatedAtDesc(
                            recipient, type, read, pageable)
                    .map(NotificationResponse::fromEntity);
        } else if (recipient != null && type != null) {
            return notificationRepository
                    .findByCustomer_Profile_UsernameContainingAndNotificationTypeContainingOrderByCreatedAtDesc(
                            recipient, type, pageable)
                    .map(NotificationResponse::fromEntity);
        } else if (recipient != null && read != null) {
            return notificationRepository
                    .findByCustomer_Profile_UsernameContainingAndIsReadOrderByCreatedAtDesc(
                            recipient, read, pageable)
                    .map(NotificationResponse::fromEntity);
        } else if (type != null && read != null) {
            return notificationRepository
                    .findByNotificationTypeContainingAndIsReadOrderByCreatedAtDesc(type, read, pageable)
                    .map(NotificationResponse::fromEntity);
        } else if (recipient != null) {
            return notificationRepository
                    .findByCustomer_Profile_UsernameContainingOrderByCreatedAtDesc(recipient, pageable)
                    .map(NotificationResponse::fromEntity);
        } else if (type != null) {
            return notificationRepository
                    .findByNotificationTypeContainingOrderByCreatedAtDesc(type, pageable)
                    .map(NotificationResponse::fromEntity);
        } else if (read != null) {
            return notificationRepository
                    .findByIsReadOrderByCreatedAtDesc(read, pageable)
                    .map(NotificationResponse::fromEntity);
        } else {
            return notificationRepository
                    .findAllByOrderByCreatedAtDesc(pageable)
                    .map(NotificationResponse::fromEntity);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationResponse getNotificationById(Integer id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        return NotificationResponse.fromEntity(notification);
    }

    @Override
    @Transactional
    public int broadcastNotification(String title, String message, String type) {
        try {
            List<Customer> allCustomers = customerRepository.findAll();

            // Kiểm tra xem có customer nào không
            if (allCustomers.isEmpty()) {
                System.out.println("No customers found in database");
                return 0;
            }

            int sentCount = 0;

            // Xử lý type an toàn
            Notification.NotificationType notificationType;
            try {
                notificationType = Notification.NotificationType.valueOf(type != null ? type.toLowerCase() : "promotion");
            } catch (IllegalArgumentException e) {
                notificationType = Notification.NotificationType.promotion;
            }

            for (Customer customer : allCustomers) {
                try {
                    Notification notification = new Notification();
                    notification.setCustomer(customer);
                    // Kết hợp title và message
                    String fullMessage = title + ": " + message;
                    notification.setMessage(fullMessage);
                    notification.setNotificationType(notificationType);
                    notificationRepository.save(notification);
                    sentCount++;
                } catch (Exception e) {
                    // Log error but continue with other customers
                    System.err.println("Error creating notification for customer " + customer.getId() + ": " + e.getMessage());
                }
            }

            return sentCount;
        } catch (Exception e) {
            throw new RuntimeException("Error broadcasting notification: " + e.getMessage(), e);
        }
    }


    @Override
    @Transactional
    public void deleteNotification(Integer id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        notificationRepository.delete(notification);
    }

    // Removed unused getNotificationStats implementation

    @Override
    @Transactional
    public int sendNotificationToCustomers(List<Integer> customerIds, String title, String message, String type) {
        try {
            if (customerIds == null || customerIds.isEmpty()) {
                throw new IllegalArgumentException("Danh sách customerIds không hợp lệ hoặc rỗng!");
            }
            int sentCount = 0;
            Notification.NotificationType notificationType;
            try {
                notificationType = Notification.NotificationType.valueOf(type != null ? type.toLowerCase() : "promotion");
            } catch (IllegalArgumentException e) {
                notificationType = Notification.NotificationType.promotion;
            }
            for (Integer customerId : customerIds) {
                try {
                    var customerOpt = customerRepository.findById(customerId);
                    if (customerOpt.isPresent()) {
                        var customer = customerOpt.get();
                        Notification notification = new Notification();
                        notification.setCustomer(customer);
                        String fullMessage = title + ": " + message;
                        notification.setMessage(fullMessage);
                        notification.setNotificationType(notificationType);
                        notificationRepository.save(notification);
                        sentCount++;
                    } else {
                        System.err.println("Customer not found with id: " + customerId);
                    }
                } catch (Exception e) {
                    System.err.println("Error sending notification to customerId " + customerId + ": " + e.getMessage());
                }
            }
            return sentCount;
        } catch (Exception e) {
            e.printStackTrace(); // Log lỗi chi tiết ra console/log file
            throw e; // Để controller trả về lỗi chi tiết hơn
        }
    }
}