package com.greenacademy.doan.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Lớp thực thể (Entity) Product, giờ đây chỉ chứa các thông tin chung.
 * Các thông tin chi tiết như màu sắc, tồn kho, hình ảnh được quản lý ở ProductVariant.
 */
@Getter
@Setter
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Integer Id;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "category", nullable = false)
    private String category;

    @Column(name = "brands", nullable = false)
    private String brands;

    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Lob
    @Column(name = "description")
    private String description;

    /**
     * BỔ SUNG: Mối quan hệ một-nhiều đến các biến thể (màu sắc, ảnh, tồn kho...).
     * cascade = CascadeType.ALL: Khi lưu Product, các Variant liên quan cũng sẽ được lưu.
     * orphanRemoval = true: Nếu một Variant bị xóa khỏi danh sách này, nó cũng sẽ bị xóa khỏi DB.
     */
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private Set<ProductVariant> variants = new LinkedHashSet<>();

    // Các mối quan hệ khác không đổi
    @OneToMany(mappedBy = "product")
    private Set<ComboItem> comboItems = new LinkedHashSet<>();

    @OneToMany(mappedBy = "product")
    private Set<OrderItem> orderItems = new LinkedHashSet<>();
}
