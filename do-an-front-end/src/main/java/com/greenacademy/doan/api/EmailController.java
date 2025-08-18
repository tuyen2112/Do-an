package com.greenacademy.doan.api;

import com.greenacademy.doan.domain.EmailTemplate;
import com.greenacademy.doan.domain.Profile;
import com.greenacademy.doan.model.request.EmailRequest;
import com.greenacademy.doan.model.request.EmailTemplateRequest;
import com.greenacademy.doan.model.response.EmailLogResponse;
import com.greenacademy.doan.model.response.EmailTemplateResponse;
import com.greenacademy.doan.repository.ProfileRepository;
import com.greenacademy.doan.service.EmailService;
import com.greenacademy.doan.service.EmailTemplateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/emails")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
@RequiredArgsConstructor
public class EmailController {

    private final EmailService emailService;
    private final EmailTemplateService emailTemplateService;
    private final ProfileRepository profileRepository;

    // Gửi email quảng cáo cho tất cả khách hàng
    @PostMapping("/send-promotion")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Map<String, Object>> sendPromotionalEmailToAllCustomers(@Valid @RequestBody EmailRequest request) {
        try {
            // Validate request
            if (request.getSubject() == null || request.getSubject().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Tiêu đề email không được để trống"
                ));
            }
            
            if (request.getContent() == null || request.getContent().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Nội dung email không được để trống"
                ));
            }
            
            List<Profile> customerProfiles = profileRepository.findByRole(Profile.Role.user);
            int sentCount = 0;
            
            for (Profile profile : customerProfiles) {
                try {
                    emailService.sendHtmlEmail(profile, request.getSubject(), request.getContent());
                    sentCount++;
                } catch (Exception e) {
                    // Log error but continue with other customers
                    System.err.println("Error sending email to " + profile.getEmail() + ": " + e.getMessage());
                }
            }
            
            return ResponseEntity.ok(Map.of(
                "message", "Đã gửi email thành công cho " + sentCount + " khách hàng",
                "sentCount", sentCount,
                "totalCustomers", customerProfiles.size()
            ));
        } catch (Exception e) {
            System.err.println("Error in sendPromotionalEmailToAllCustomers: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Lỗi khi gửi email: " + e.getMessage()
            ));
        }
    }

    // Gửi email cho một khách hàng cụ thể
    @PostMapping("/send-to-customer/{customerId}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Map<String, Object>> sendEmailToCustomer(
            @PathVariable Integer customerId,
            @RequestBody EmailRequest request) {
        try {
            Profile profile = profileRepository.findById(customerId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng"));
            
            emailService.sendHtmlEmail(profile, request.getSubject(), request.getContent());
            
            return ResponseEntity.ok(Map.of(
                "message", "Đã gửi email thành công cho " + profile.getFullName(),
                "recipientEmail", profile.getEmail()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Lỗi khi gửi email: " + e.getMessage()
            ));
        }
    }

    // Gửi email cho danh sách khách hàng
    @PostMapping("/send-to-customers")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Map<String, Object>> sendEmailToCustomers(
            @RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Integer> customerIds = (List<Integer>) request.get("customerIds");
            String subject = (String) request.get("subject");
            String content = (String) request.get("content");
            
            int sentCount = 0;
            for (Integer customerId : customerIds) {
                try {
                    Profile profile = profileRepository.findById(customerId)
                            .orElse(null);
                    if (profile != null) {
                        emailService.sendHtmlEmail(profile, subject, content);
                        sentCount++;
                    }
                } catch (Exception e) {
                    // Log error but continue
                }
            }
            
            return ResponseEntity.ok(Map.of(
                "message", "Đã gửi email thành công cho " + sentCount + " khách hàng",
                "sentCount", sentCount,
                "totalRequested", customerIds.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Lỗi khi gửi email: " + e.getMessage()
            ));
        }
    }

    // Quản lý Email Templates
    @GetMapping("/templates")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Page<EmailTemplateResponse>> getAllEmailTemplates(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = Pageable.ofSize(size).withPage(page);
        Page<EmailTemplateResponse> templates = emailTemplateService.getAllEmailTemplates(pageable);
        return ResponseEntity.ok(templates);
    }

    @GetMapping("/templates/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<EmailTemplateResponse> getEmailTemplateById(@PathVariable Integer id) {
        EmailTemplateResponse template = emailTemplateService.getEmailTemplateById(id);
        return ResponseEntity.ok(template);
    }

    @PostMapping("/templates")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<EmailTemplateResponse> createEmailTemplate(@RequestBody EmailTemplateRequest request) {
        EmailTemplateResponse template = emailTemplateService.createEmailTemplate(request);
        return ResponseEntity.ok(template);
    }

    @PutMapping("/templates/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<EmailTemplateResponse> updateEmailTemplate(
            @PathVariable Integer id,
            @RequestBody EmailTemplateRequest request) {
        EmailTemplateResponse template = emailTemplateService.updateEmailTemplate(id, request);
        return ResponseEntity.ok(template);
    }

    @DeleteMapping("/templates/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Map<String, String>> deleteEmailTemplate(@PathVariable Integer id) {
        emailTemplateService.deleteEmailTemplate(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa template thành công"));
    }

    // Thống kê email
    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Map<String, Object>> getEmailStats() {
        Map<String, Object> stats = emailService.getEmailStats();
        return ResponseEntity.ok(stats);
    }

    // Lịch sử email logs
    @GetMapping("/logs")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Page<EmailLogResponse>> getEmailLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String recipient,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo) {
        try {
            System.out.println("Received request - page: " + page + ", size: " + size + 
                             ", recipient: " + recipient + ", status: " + status +
                             ", dateFrom: " + dateFrom + ", dateTo: " + dateTo);
            
            Pageable pageable = Pageable.ofSize(size).withPage(page);
            Page<EmailLogResponse> logs = emailService.getAllEmailLogs(pageable, recipient, status);
            
            System.out.println("Returning " + logs.getContent().size() + " logs");
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            System.err.println("Error in getEmailLogs: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }

    @GetMapping("/logs/recent")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<List<EmailLogResponse>> getRecentEmailLogs(
            @RequestParam(defaultValue = "10") int limit) {
        List<EmailLogResponse> recentLogs = emailService.getRecentEmailLogs(limit);
        return ResponseEntity.ok(recentLogs);
    }

    @DeleteMapping("/logs/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Map<String, String>> deleteEmailLog(@PathVariable Long id) {
        emailService.deleteEmailLog(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa log thành công"));
    }

    @PostMapping("/logs/cleanup")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Map<String, Object>> cleanupOldEmailLogs(
            @RequestParam(defaultValue = "30") int daysOld) {
        int deletedCount = emailService.cleanupOldEmailLogs(daysOld);
        return ResponseEntity.ok(Map.of(
            "message", "Đã xóa " + deletedCount + " log cũ",
            "deletedCount", deletedCount
        ));
    }
} 