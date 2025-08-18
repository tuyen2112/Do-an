package com.greenacademy.doan.model.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO for updating an existing customer's information (by an admin).
 * All fields are optional, only provided fields will be updated.
 */
@Data
public class CustomerUpdateRequest {

    /**
     * The customer's full name.
     */
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    private String fullName;

    /**
     * The customer's phone number.
     */
    @Size(min = 10, max = 15, message = "Phone number must be between 10 and 15 characters")
    private String phone;

    /**
     * The customer's email address.
     */
    @Email(message = "Please provide a valid email address")
    private String email;

    /**
     * The customer's address.
     */
    private String address;

    /**
     * The ID of the customer tier to assign.
     * Allows an admin to manually set a customer's loyalty tier.
     */
    private Integer tierId;
}