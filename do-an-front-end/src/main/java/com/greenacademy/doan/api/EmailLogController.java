package com.greenacademy.doan.api;

import com.greenacademy.doan.model.response.EmailLogResponse;
import com.greenacademy.doan.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/email-logs")
@CrossOrigin(origins = "*")
public class EmailLogController {

    @Autowired
    private EmailService emailService;

    @GetMapping
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Page<EmailLogResponse>> getAllEmailLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String recipient,
            @RequestParam(required = false) String status) {
        
        Pageable pageable = Pageable.ofSize(size).withPage(page);
        Page<EmailLogResponse> emailLogs = emailService.getAllEmailLogs(pageable, recipient, status);
        return ResponseEntity.ok(emailLogs);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<EmailLogResponse> getEmailLogById(@PathVariable Long id) {
        EmailLogResponse emailLog = emailService.getEmailLogById(id);
        return ResponseEntity.ok(emailLog);
    }

    @GetMapping("/recent")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<List<EmailLogResponse>> getRecentEmailLogs(
            @RequestParam(defaultValue = "10") int limit) {
        List<EmailLogResponse> recentLogs = emailService.getRecentEmailLogs(limit);
        return ResponseEntity.ok(recentLogs);
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<?> getEmailStats() {
        return ResponseEntity.ok(emailService.getEmailStats());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<?> deleteEmailLog(@PathVariable Long id) {
        emailService.deleteEmailLog(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/cleanup")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<?> cleanupOldEmailLogs(
            @RequestParam(defaultValue = "30") int daysOld) {
        int deletedCount = emailService.cleanupOldEmailLogs(daysOld);
        return ResponseEntity.ok(Map.of("deletedCount", deletedCount));
    }
} 