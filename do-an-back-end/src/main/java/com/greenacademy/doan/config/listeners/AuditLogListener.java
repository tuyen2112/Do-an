package com.greenacademy.doan.config.listeners;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.greenacademy.doan.config.annotations.Audited;
import com.greenacademy.doan.domain.AuditLog;
import com.greenacademy.doan.domain.Profile;
import com.greenacademy.doan.repository.AuditLogRepository;
import com.greenacademy.doan.util.BeanUtil;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostRemove;
import jakarta.persistence.PostUpdate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class AuditLogListener {

    @PostPersist
    public void afterCreate(Object entity) {
        writeLog("CREATE", null, entity);
    }

    @PostUpdate
    public void afterUpdate(Object entity) {
        writeLog("UPDATE", null, entity);
    }

    @PostRemove
    public void afterDelete(Object entity) {
        writeLog("DELETE", entity, null);
    }

    private void writeLog(String action, Object oldEntity, Object newEntity) {
        Object entity = (newEntity != null) ? newEntity : oldEntity;

        if (!entity.getClass().isAnnotationPresent(Audited.class)) {
            return;
        }

        try {
            AuditLogRepository auditLogRepository = BeanUtil.getBean(AuditLogRepository.class);
            ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

            AuditLog log = new AuditLog();
            log.setAction(action);
            log.setTableName(entity.getClass().getSimpleName());

            // --- PHẦN LOGIC LIÊN QUAN ĐẾN recordId ĐÃ ĐƯỢC XÓA BỎ ---
            // Dòng code log.setRecordId(...) đã được xóa.
            // Phương thức helper getRecordId(...) cũng đã được xóa.
            // ---------------------------------------------------------

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof Profile) {
                log.setProfile((Profile) authentication.getPrincipal());
            }

            if (oldEntity != null) {
                log.setOldData(objectMapper.writeValueAsString(oldEntity));
            }
            if (newEntity != null) {
                log.setNewData(objectMapper.writeValueAsString(newEntity));
            }

            auditLogRepository.save(log);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}