package com.greenacademy.doan.model.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO for creating a new customer account (by an admin).
 * Contains all necessary information for both a profile and a customer record.
 */
@Data
public class CustomerCreateRequest {

    /**
     * The new customer's username. Must be unique.
     */
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    /**
     * The new customer's initial password.
     */
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;

    /**
     * The new customer's email address. Must be unique.
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

    /**
     * The new customer's full name.
     */
    @NotBlank(message = "Full name is required")
    private String fullName;

    /**
     * The new customer's phone number.
     */
    @NotBlank(message = "Phone number is required")
    private String phone;

    /**
     * The new customer's address (optional at creation).
     */
    private String address;
}