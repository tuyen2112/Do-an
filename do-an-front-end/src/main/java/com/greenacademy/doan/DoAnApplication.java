package com.greenacademy.doan;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync; // <-- THÊM IMPORT NÀY
import org.springframework.scheduling.annotation.EnableScheduling; // <-- Thêm luôn để chạy tác vụ định kỳ

@SpringBootApplication
@EnableAsync // <-- THÊM ANNOTATION NÀY ĐỂ KÍCH HOẠT @Async
@EnableScheduling // <-- Annotation này để kích hoạt @Scheduled
public class DoAnApplication {

    public static void main(String[] args) {
        SpringApplication.run(DoAnApplication.class, args);
    }

}