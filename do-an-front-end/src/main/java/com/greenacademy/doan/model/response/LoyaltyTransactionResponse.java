package com.greenacademy.doan.model.response;

import com.greenacademy.doan.domain.LoyaltyTransaction;
import lombok.Builder;
import lombok.Data;
import java.time.Instant;

@Data
@Builder
public class LoyaltyTransactionResponse {
    private Long transactionId;
    private Integer customerId;
    private String customerName;
    private String transactionType;
    private Integer points;
    private String reason;
    private Instant transactionDate;

    public static LoyaltyTransactionResponse fromEntity(LoyaltyTransaction transaction) {
        String transactionType;
        if (transaction.getPointsEarned() > 0) {
            transactionType = "EARNED";
        } else if (transaction.getPointsEarned() < 0) {
            transactionType = "USED";
        } else {
            transactionType = "ADJUSTED";
        }
        
        return LoyaltyTransactionResponse.builder()
                .transactionId(transaction.getId().longValue())
                .customerId(transaction.getLoyalty().getCustomer().getId())
                .customerName(transaction.getLoyalty().getCustomer().getProfile().getFullName())
                .transactionType(transactionType)
                .points(transaction.getPointsEarned())
                .reason(transaction.getDescription())
                .transactionDate(transaction.getTransactionDate())
                .build();
    }
} 