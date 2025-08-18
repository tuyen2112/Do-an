package com.greenacademy.doan.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "email_logs")
public class EmailLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id", nullable = false)
    private Integer id;

    @Size(max = 100)
    @NotNull
    @Column(name = "recipient_email", nullable = false, length = 100)
    private String recipientEmail;

    @Size(max = 255)
    @Column(name = "subject")
    private String subject;

    @Lob
    @Column(name = "body")
    private String body;

    @ColumnDefault("'sent'")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EmailStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    public enum EmailStatus {
        sent,
        failed,
        pending
    }


    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "sent_at")
    private Instant sentAt;

    @PrePersist
    protected void onCreate() {
        if (sentAt == null) {
            sentAt = Instant.now();
        }
    }
}