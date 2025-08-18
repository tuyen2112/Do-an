package com.greenacademy.doan.model.response;

import com.greenacademy.doan.domain.CustomerTier;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CustomerTierResponse {
    private Integer tierId;
    private String tierName;
    private int minPoints;
    private BigDecimal discountPercent;

    public static CustomerTierResponse fromEntity(CustomerTier tier) {
        return CustomerTierResponse.builder()
                .tierId(tier.getId())
                .tierName(tier.getTierName())
                .minPoints(tier.getMinPoints())
                .discountPercent(tier.getDiscountPercent())
                .build();
    }
}