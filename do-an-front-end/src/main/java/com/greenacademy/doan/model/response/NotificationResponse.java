package com.greenacademy.doan.model.response;

import com.greenacademy.doan.domain.Notification;
import lombok.Builder;
import lombok.Data;
import java.time.Instant;

@Data
@Builder
public class NotificationResponse {
    private Integer notificationId;
    private String title;
    private String message;
    private boolean isRead;
    private String notificationType;
    private Instant createdAt;
    private String link; // Một đường link để người dùng click vào (vd: /orders/123)
    private String recipientName;
    private String recipientEmail;
    private Integer customerId;

    public static NotificationResponse fromEntity(Notification notification) {
        String link = "";
        if (notification.getOrder() != null) {
            link = "/orders/" + notification.getOrder().getOrderId();
        } else if (notification.getBooking() != null) {
            link = "/bookings/" + notification.getBooking().getId();
        }

        // Tách title và message từ fullMessage
        String fullMessage = notification.getMessage();
        String title = fullMessage;
        String message = fullMessage;
        
        // Nếu message có format "Title: Message" thì tách ra
        if (fullMessage.contains(": ")) {
            String[] parts = fullMessage.split(": ", 2);
            title = parts[0];
            message = parts[1];
        } else {
            // Nếu không có format title:message, sử dụng message làm title và để message rỗng
            title = fullMessage;
            message = "";
        }

        return NotificationResponse.builder()
                .notificationId(notification.getId())
                .title(title)
                .message(message)
                .isRead(notification.getIsRead() != null ? notification.getIsRead() : false)
                .notificationType(notification.getNotificationType().name())
                .createdAt(notification.getCreatedAt())
                .link(link)
                .recipientName(notification.getCustomer() != null && notification.getCustomer().getProfile() != null ? notification.getCustomer().getProfile().getFullName() : null)
                .recipientEmail(notification.getCustomer() != null && notification.getCustomer().getProfile() != null ? notification.getCustomer().getProfile().getEmail() : null)
                .customerId(notification.getCustomer() != null ? notification.getCustomer().getId() : null)
                .build();
    }
}