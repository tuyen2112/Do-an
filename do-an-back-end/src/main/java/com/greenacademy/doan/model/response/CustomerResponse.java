package com.greenacademy.doan.model.response;

import com.greenacademy.doan.domain.Customer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * DTO for returning customer details to an admin or staff member.
 */
@Data
@Builder
@NoArgsConstructor      // Add for full Lombok functionality with Builder
@AllArgsConstructor     // Add for full Lombok functionality with Builder
public class CustomerResponse {
    private Integer customerId;
    private Integer profileId;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private String tierName; // Show tier name instead of just ID
    private Instant joinedDate;

    /**
     * A static factory method to convert a Customer entity to its DTO representation.
     * @param customer The Customer entity from the database.
     * @return A CustomerResponse object filled with client-safe information.
     */
    public static CustomerResponse fromEntity(Customer customer) {
        if (customer == null) {
            return null;
        }

        // Safely get the tier name, providing a default if it's null
        String tierName = (customer.getTier() != null) ? customer.getTier().getTierName() : "N/A";

        return CustomerResponse.builder()
                .customerId(customer.getId())
                .profileId(customer.getProfile().getId())
                .fullName(customer.getProfile().getFullName())
                .email(customer.getProfile().getEmail())
                .phone(customer.getProfile().getPhone())
                .address(customer.getProfile().getAddress())
                .tierName(tierName)
                .joinedDate(customer.getCreatedAt())
                .build();
    }
}