package com.greenacademy.doan.model.response;

import com.greenacademy.doan.domain.Customer;
import com.greenacademy.doan.domain.Loyalty;
import com.greenacademy.doan.domain.Profile;
import lombok.Builder;
import lombok.Data;
import java.time.Instant;

@Data
@Builder
public class LoyaltyResponse {
    private Integer loyaltyId;
    private Integer customerId;
    private String customerName;
    private Integer currentPoints;
    private Integer totalEarnedPoints;
    private Integer totalUsedPoints;
    private String tier;
    private Instant lastUpdated;

    public static LoyaltyResponse fromEntity(Loyalty loyalty) {
        try {
            System.out.println("=== LoyaltyResponse.fromEntity starting ===");
            System.out.println("Loyalty ID: " + loyalty.getId());
            
            // Get customer
            System.out.println("Getting customer...");
            Customer customer = loyalty.getCustomer();
            System.out.println("Customer ID: " + customer.getId());
            
            // Get profile - handle lazy loading
            System.out.println("Getting profile...");
            Profile profile = null;
            try {
                profile = customer.getProfile();
                System.out.println("Profile ID: " + profile.getId());
                System.out.println("Full name: " + profile.getFullName());
            } catch (Exception e) {
                System.err.println("Error getting profile: " + e.getMessage());
                // Return a simple response without profile details
                return LoyaltyResponse.builder()
                        .loyaltyId(loyalty.getId())
                        .customerId(customer.getId())
                        .customerName("Unknown Customer")
                        .currentPoints(loyalty.getPoints())
                        .totalEarnedPoints(loyalty.getPoints())
                        .totalUsedPoints(0)
                        .tier("Bronze")
                        .lastUpdated(null)
                        .build();
            }
            
            // Get tier
            System.out.println("Getting tier...");
            String tierName = "Bronze";
            try {
                if (customer.getTier() != null) {
                    tierName = customer.getTier().getTierName();
                    System.out.println("Tier: " + tierName);
                } else {
                    System.out.println("No tier assigned, using default: Bronze");
                }
            } catch (Exception e) {
                System.err.println("Error getting tier: " + e.getMessage());
                tierName = "Bronze";
            }
            
            // Build response
            System.out.println("Building response...");
            LoyaltyResponse response = LoyaltyResponse.builder()
                    .loyaltyId(loyalty.getId())
                    .customerId(customer.getId())
                    .customerName(profile.getFullName())
                    .currentPoints(loyalty.getPoints())
                    .totalEarnedPoints(loyalty.getPoints())
                    .totalUsedPoints(0)
                    .tier(tierName)
                    .lastUpdated(customer.getUpdatedAt())
                    .build();
            
            System.out.println("Response built successfully");
            return response;
            
        } catch (Exception e) {
            System.err.println("=== ERROR in LoyaltyResponse.fromEntity ===");
            System.err.println("Loyalty ID: " + (loyalty != null ? loyalty.getId() : "NULL"));
            System.err.println("Error: " + e.getMessage());
            System.err.println("Error type: " + e.getClass().getSimpleName());
            e.printStackTrace();
            throw e;
        }
    }
} 