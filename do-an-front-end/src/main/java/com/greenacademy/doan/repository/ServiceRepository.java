package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.Service;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// ...existing code...

/**
 * Giao diện Repository cho thực thể {@link Service}.
 * Cung cấp các phương thức CRUD (Tạo, Đọc, Cập nhật, Xóa) và phân trang cho các dịch vụ.
 */
@Repository
public interface ServiceRepository extends JpaRepository<Service, Integer> {

    // ...existing code...
    // Tìm kiếm dịch vụ theo tên, giá, thời gian (phân trang)
    org.springframework.data.domain.Page<Service> findByServiceNameContainingIgnoreCaseAndPriceBetweenAndDurationBetween(
        String serviceName, int priceMin, int priceMax, int durationMin, int durationMax, org.springframework.data.domain.Pageable pageable);
}