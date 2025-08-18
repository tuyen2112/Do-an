package com.greenacademy.doan.config.aop; // Tạo package mới cho AOP

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Đây là một Annotation tùy chỉnh.
 * Nó được dùng để đánh dấu các phương thức trong Service mà chúng ta muốn
 * hệ thống AOP tự động ghi lại vào bảng audit_logs.
 */
@Target(ElementType.METHOD) // Annotation này chỉ có thể được áp dụng cho các phương thức.
@Retention(RetentionPolicy.RUNTIME) // Annotation này sẽ tồn tại lúc ứng dụng chạy để AOP có thể đọc được.
public @interface Auditable {

    /**
     * Một tham số bắt buộc của annotation.
     * Dùng để định nghĩa tên của hành động sẽ được ghi vào log.
     * Ví dụ: @Auditable(action = "CREATE_PRODUCT")
     */
    String action();
}