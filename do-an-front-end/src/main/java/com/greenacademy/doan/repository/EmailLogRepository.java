package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.EmailLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EmailLogRepository extends JpaRepository<EmailLog, Integer> {

    /**
     * Tìm kiếm theo email người nhận
     */
    Page<EmailLog> findByRecipientEmailOrderBySentAtDesc(String recipientEmail, Pageable pageable);

    /**
     * Tìm kiếm theo email người nhận (chứa từ khóa)
     */
    Page<EmailLog> findByRecipientEmailContainingOrderBySentAtDesc(String recipientEmail, Pageable pageable);

    /**
     * Tìm kiếm theo trạng thái
     */
    Page<EmailLog> findByStatusOrderBySentAtDesc(EmailLog.EmailStatus status, Pageable pageable);

    /**
     * Tìm kiếm theo email và trạng thái
     */
    Page<EmailLog> findByRecipientEmailContainingAndStatusOrderBySentAtDesc(
            String recipientEmail, EmailLog.EmailStatus status, Pageable pageable);

    /**
     * Lấy tất cả theo thứ tự thời gian gửi giảm dần
     */
    Page<EmailLog> findAllByOrderBySentAtDesc(Pageable pageable);

    /**
     * Lấy 10 log gần nhất
     */
    List<EmailLog> findTop10ByOrderBySentAtDesc();

    /**
     * Đếm theo trạng thái
     */
    long countByStatus(EmailLog.EmailStatus status);

    /**
     * Xóa log cũ
     */
    @Modifying
    @Query("DELETE FROM EmailLog e WHERE e.sentAt < :date")
    int deleteBySentAtBefore(@Param("date") LocalDateTime date);
}