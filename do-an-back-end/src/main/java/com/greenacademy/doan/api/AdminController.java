package com.greenacademy.doan.api;

import com.greenacademy.doan.model.request.ChangeRoleRequest;
import com.greenacademy.doan.model.request.UserCreationRequest;
import com.greenacademy.doan.model.request.UserUpdateRequest;
import com.greenacademy.doan.model.response.AuditLogResponse;
import com.greenacademy.doan.model.response.UserResponse;
import com.greenacademy.doan.model.response.StaffResponse;
import com.greenacademy.doan.service.AuditLogService;
import com.greenacademy.doan.service.EmailService;
import com.greenacademy.doan.service.UserService;
import com.greenacademy.doan.service.StaffService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller chỉ chứa các endpoint quản trị ở cấp độ hệ thống.
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAuthority('admin')") // Chỉ admin mới truy cập được các API này
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final AuditLogService auditLogService;
    private final EmailService emailService;
    private final StaffService staffService;


    // =============== USER MANAGEMENT ===============

    @GetMapping("/users")
    public ResponseEntity<Page<UserResponse>> getAllUsers(
            Pageable pageable,
            @RequestParam(required = false) String role) {
        if (role != null && !role.isEmpty()) {
            return ResponseEntity.ok(userService.getUsersByRole(role, pageable));
        }
        return ResponseEntity.ok(userService.getAllUsers(pageable));
    }

    /**
     * Search users by keyword (username, email, fullName, phone)
     */
    @GetMapping("/users/search")
    public ResponseEntity<Page<UserResponse>> searchUsers(
            @RequestParam String keyword,
            Pageable pageable) {
        return ResponseEntity.ok(userService.searchUsers(keyword, pageable));
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody UserCreationRequest request) {
        UserResponse createdUser = userService.createUser(request);
        return ResponseEntity.ok(createdUser);
    }

    @PutMapping("/users/{userId}/role")
    public ResponseEntity<UserResponse> changeUserRole(
            @PathVariable Integer userId,
            @Valid @RequestBody ChangeRoleRequest request) {
        return ResponseEntity.ok(userService.changeUserRole(userId, request.getNewRole()));
    }

    @PutMapping("/users/{userId}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Integer userId,
            @Valid @RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok(userService.updateUser(userId, request));
    }

    // =============== AUDIT & MONITORING ===============
    @GetMapping("/audit-logs")
    public ResponseEntity<Page<AuditLogResponse>> getAllAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        Pageable pageable = Pageable.ofSize(size).withPage(page);
        return ResponseEntity.ok(auditLogService.getAuditLogs(pageable, username, action, entityType, from, to));
    }

    @GetMapping("/audit-logs/{id}")
    public ResponseEntity<AuditLogResponse> getAuditLogById(@PathVariable Long id) {
        return ResponseEntity.ok(auditLogService.getAuditLogById(id));
    }

    @DeleteMapping("/audit-logs/cleanup")
    public ResponseEntity<?> cleanupOldAuditLogs(@RequestParam(defaultValue = "90") int daysOld) {
        int deleted = auditLogService.cleanupOldAuditLogs(daysOld);
        return ResponseEntity.ok(java.util.Map.of("deleted", deleted));
    }

    // =============== EMAIL CONFIGURATION ===============
    @GetMapping("/email-config")
    public ResponseEntity<?> getEmailConfig() {
        try {
            return ResponseEntity.ok(emailService.getEmailConfig());
        } catch (Exception e) {
            return ResponseEntity.status(500).body(java.util.Map.of("error", e.getMessage()));
        }
    }


}