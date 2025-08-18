package com.greenacademy.doan.config.aop;

import com.greenacademy.doan.domain.AuditLog;
import com.greenacademy.doan.domain.Profile;
import com.greenacademy.doan.repository.AuditLogRepository;
import jakarta.persistence.Id;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Aspect // Đánh dấu đây là một Aspect
@Component // Để Spring quản lý nó như một Bean
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogRepository auditLogRepository;

    // Advice này sẽ chạy SAU KHI một phương thức được đánh dấu @Auditable trả về kết quả thành công
    @AfterReturning(pointcut = "@annotation(Auditable)", returning = "returnedObject")
    public void logAction(JoinPoint joinPoint, Object returnedObject) {
        // Lấy thông tin người dùng đang đăng nhập
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Profile)) {
            return; // Không ghi log nếu không có user hoặc user không đúng loại
        }
        Profile currentUser = (Profile) authentication.getPrincipal();

        // Lấy thông tin từ annotation
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Auditable auditableAnnotation = method.getAnnotation(Auditable.class);

        // Chuẩn bị thông tin để ghi log
        AuditLog log = new AuditLog();
        log.setProfile(currentUser);
        log.setAction(auditableAnnotation.action());

        if (returnedObject != null) {
            // Dùng reflection để lấy tên bảng và ID của record vừa được xử lý
            String tableName = returnedObject.getClass().getSimpleName().toLowerCase() + "s";
            log.setTableName(tableName);

            try {
                Integer recordId = getRecordId(returnedObject);
                log.setNewData(String.format("User '%s' performed action '%s' on table '%s' for record ID %d",
                        currentUser.getUsername(), auditableAnnotation.action(), tableName, recordId));
            } catch (Exception e) {
                // Bỏ qua nếu không tìm thấy ID
                log.setNewData(String.format("User '%s' performed action '%s' on table '%s'",
                        currentUser.getUsername(), auditableAnnotation.action(), tableName));
            }
        } else {
            log.setOldData(String.format("User '%s' performed action '%s'",
                    currentUser.getUsername(), auditableAnnotation.action()));
        }

        auditLogRepository.save(log);
    }

    // Helper method để tìm ID từ object trả về
    private Integer getRecordId(Object obj) throws IllegalAccessException {
        for (Field field : obj.getClass().getDeclaredFields()) {
            if (field.isAnnotationPresent(Id.class)) {
                field.setAccessible(true);
                return (Integer) field.get(obj);
            }
        }
        return null;
    }
}