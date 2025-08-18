package com.greenacademy.doan.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "services")
public class Service {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "service_id", nullable = false)
    private Integer id;

    @Size(max = 100)
    @NotNull
    @Column(name = "service_name", nullable = false, length = 100)
    private String serviceName;

    @Lob
    @Column(name = "description")
    private String description;

    @Lob
    @Column(name = "image_url")
    private String imageUrl;

    @NotNull
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @NotNull
    @Column(name = "duration", nullable = false)
    private Integer duration;

    @OneToMany(mappedBy = "service")
    private Set<Booking> bookings = new LinkedHashSet<>();

    @OneToMany(mappedBy = "service")
    private Set<ComboItem> comboItems = new LinkedHashSet<>();

    @OneToMany(mappedBy = "service")
    private Set<OrderItem> orderItems = new LinkedHashSet<>();

    @Size(max = 50)
    @Column(name = "sku", length = 50)
    private String sku;

}