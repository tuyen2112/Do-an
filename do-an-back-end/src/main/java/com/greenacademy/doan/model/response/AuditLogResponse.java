package com.greenacademy.doan.model.response;

import com.greenacademy.doan.domain.AuditLog;
import java.time.Instant;

public class AuditLogResponse {
    private Integer logId;
    private String username;
    private String action;
    private String tableName;
    private String oldData;
    private String newData;
    private Instant createdAt;

    // Default constructor
    public AuditLogResponse() {}

    // Constructor with all fields
    public AuditLogResponse(Integer logId, String username, String action, String tableName,
                            String oldData, String newData, Instant createdAt) {
        this.logId = logId;
        this.username = username;
        this.action = action;
        this.tableName = tableName;
        this.oldData = oldData;
        this.newData = newData;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Integer getLogId() { return logId; }
    public void setLogId(Integer logId) { this.logId = logId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }

    public String getOldData() { return oldData; }
    public void setOldData(String oldData) { this.oldData = oldData; }

    public String getNewData() { return newData; }
    public void setNewData(String newData) { this.newData = newData; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    // Static factory method
    public static AuditLogResponse fromEntity(AuditLog log) {
        return new AuditLogResponse(
                log.getLogid(),
                log.getProfile() != null ? log.getProfile().getUsername() : null,
                log.getAction(),
                log.getTableName(),
                log.getOldData(),
                log.getNewData(),
                log.getCreatedAt()
        );
    }
}