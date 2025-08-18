package com.greenacademy.doan.model.response;

import com.greenacademy.doan.domain.DiscountCode;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class DiscountCodeResponse {
    private Integer discountCodeId;
    private String code;
    private BigDecimal discountPercent;
    private LocalDate startDate;
    private LocalDate endDate;
    private int maxUses;
    private int usedCount;
    private BigDecimal minOrderAmount;
    private boolean isActive; // Calculated field for convenience

    public static DiscountCodeResponse fromEntity(DiscountCode discountCode) {
        LocalDate today = LocalDate.now();
        boolean active = !today.isBefore(discountCode.getStartDate()) && !today.isAfter(discountCode.getEndDate());

        return DiscountCodeResponse.builder()
                .discountCodeId(discountCode.getId())
                .code(discountCode.getCode())
                .discountPercent(discountCode.getDiscountPercent())
                .startDate(discountCode.getStartDate())
                .endDate(discountCode.getEndDate())
                .maxUses(discountCode.getMaxUses())
                .usedCount(discountCode.getUsedCount())
                .minOrderAmount(discountCode.getMinOrderAmount())
                .isActive(active)
                .build();
    }
}