// ...existing code...

    
package com.greenacademy.doan.api;

import com.greenacademy.doan.domain.Customer;
import com.greenacademy.doan.model.response.CustomerSimpleResponse;
import com.greenacademy.doan.model.response.NotificationResponse;
import com.greenacademy.doan.repository.CustomerRepository;
import com.greenacademy.doan.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * Controller cho phép người dùng đã đăng nhập quản lý thông báo của họ.
 */
@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("isAuthenticated()") // Tất cả các API trong đây đều yêu cầu đăng nhập
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final CustomerRepository customerRepository;

    /**
     * Lấy danh sách thông báo của người dùng đang đăng nhập (có phân trang).
     * GET /api/notifications/me
     */
    @GetMapping("/me")
    public ResponseEntity<Page<NotificationResponse>> getMyNotifications(Pageable pageable) {
        return ResponseEntity.ok(notificationService.getMyNotifications(pageable));
    }

    /**
     * Lấy số lượng thông báo chưa đọc.
     * GET /api/notifications/me/unread-count
     */
    @GetMapping("/me/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount() {
        long count = notificationService.getUnreadNotificationCount();
        return ResponseEntity.ok(Map.of("unreadCount", count));
    }

    /**
     * Đánh dấu một thông báo cụ thể là đã đọc.
     * PATCH /api/notifications/{id}/read
     */
    @PatchMapping("/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Integer id) {
        notificationService.markNotificationAsRead(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Đánh dấu tất cả thông báo là đã đọc.
     * POST /api/notifications/me/read-all
     */
    @PostMapping("/me/read-all")
    public ResponseEntity<Void> markAllAsRead() {
        notificationService.markAllNotificationsAsRead();
        return ResponseEntity.noContent().build();
    }

    // =============== ADMIN METHODS ===============
    
    /**
     * Lấy tất cả thông báo với lọc và tìm kiếm (admin)
     * GET /api/notifications/admin/all
     */
    @GetMapping("/admin/all")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Page<NotificationResponse>> getAllNotifications(
            Pageable pageable,
            @RequestParam(required = false) String recipient,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Boolean read,
            @RequestParam(required = false) String searchText) {
        return ResponseEntity.ok(notificationService.getAllNotifications(pageable, recipient, type, read, searchText));
    }

    /**
     * Lấy thông báo theo ID (admin)
     * GET /api/notifications/admin/{id}
     */
    @GetMapping("/admin/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<NotificationResponse> getNotificationById(@PathVariable Integer id) {
        return ResponseEntity.ok(notificationService.getNotificationById(id));
    }

    /**
     * Xóa thông báo (admin)
     * DELETE /api/notifications/admin/{id}
     */
    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Map<String, String>> deleteNotification(@PathVariable Integer id) {
        notificationService.deleteNotification(id);
        return ResponseEntity.ok(Map.of("message", "Notification deleted successfully"));
    }

    /**
     * Lấy danh sách khách hàng cho admin (admin)
     * GET /api/notifications/admin/customers
     */
    @GetMapping("/admin/customers")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<List<CustomerSimpleResponse>> getCustomerList() {
        List<CustomerSimpleResponse> customers = customerRepository.findAllCustomerSimpleResponses();
        return ResponseEntity.ok(customers);
    }

    /**
     * Lấy thống kê thông báo (admin)
     * GET /api/notifications/admin/stats
     */
    @GetMapping("/admin/stats")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Map<String, Object>> getNotificationStats() {
        return ResponseEntity.ok(notificationService.getNotificationStats());
    }

        /**
     * Tạo thông báo mới cho nhiều khách hàng (admin) - endpoint tương thích cũ
     * POST /api/notifications/admin/send
     */
    @PostMapping("/admin/send")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Map<String, Object>> sendNotificationToCustomers(
            @RequestParam String title,
            @RequestParam String message,
            @RequestParam(defaultValue = "promotion") String type,
            @RequestParam List<Integer> customerIds) {
        if (customerIds == null || customerIds.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                "message", "customerIds is required and cannot be empty"
            ));
        }
        int sentCount = notificationService.sendNotificationToCustomers(customerIds, title, message, type);
        return ResponseEntity.ok(Map.of(
                "message", "Notification sent successfully",
                "sentCount", sentCount
        ));
    }

    /**
     * Gửi broadcast notification cho tất cả khách hàng (admin)
     * POST /api/notifications/admin/broadcast
     */
    @PostMapping("/admin/broadcast")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Map<String, Object>> broadcastNotification(
            @RequestParam String title,
            @RequestParam String message,
            @RequestParam(defaultValue = "promotion") String type) {
        int sentCount = notificationService.broadcastNotification(title, message, type);
        return ResponseEntity.ok(Map.of(
                "message", "Notification broadcasted successfully",
                "sentCount", sentCount
        ));
    }

    // Đã xoá endpoint /admin/create theo yêu cầu
}