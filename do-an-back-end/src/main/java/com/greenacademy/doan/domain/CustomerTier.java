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
@Table(name = "customer_tiers")
public class CustomerTier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tier_id", nullable = false)
    private Integer id;

    @Size(max = 50)
    @NotNull
    @Column(name = "tier_name", nullable = false, length = 50)
    private String tierName;

    @NotNull
    @Column(name = "min_points", nullable = false)
    private Integer minPoints;

    @NotNull
    @Column(name = "discount_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal discountPercent;

    @OneToMany(mappedBy = "tier")
    private Set<com.greenacademy.doan.domain.Customer> customers = new LinkedHashSet<>();

}