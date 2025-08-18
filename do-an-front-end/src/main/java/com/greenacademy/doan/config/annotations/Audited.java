package com.greenacademy.doan.config.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation này được dùng như một "marker" để đánh dấu các lớp Entity
 * mà hệ thống AuditLogListener cần phải theo dõi.
 */
@Retention(RetentionPolicy.RUNTIME) // Đảm bảo annotation tồn tại lúc chạy
@Target(ElementType.TYPE)           // Chỉ có thể được áp dụng cho các lớp (TYPE)
public @interface Audited {
}