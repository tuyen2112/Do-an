package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {

    // Tìm các đơn hàng của một khách hàng dựa trên username của profile, sắp xếp theo ngày tạo mới nhất
    Page<Order> findByCustomerProfileUsernameOrderByOrderDateDesc(String username, Pageable pageable);
    
    // Đếm đơn hàng trong khoảng thời gian
    long countByOrderDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    // Lấy 10 đơn hàng gần đây nhất
    @Query("SELECT o FROM Order o ORDER BY o.orderDate DESC")
    List<Order> findTop10ByOrderByOrderDateDesc(Pageable pageable);

    // Lấy tổng doanh thu trong khoảng thời gian cho các đơn hàng đã hoàn thành
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.orderDate BETWEEN :start AND :end AND UPPER(o.status) = 'COMPLETED'")
    BigDecimal getMonthlyRevenue(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}