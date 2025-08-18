package com.greenacademy.doan.model.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO for creating or updating a staff member's account.
 * This is typically used in an administrative function.
 */
@Data
public class StaffRequest {

    /**
     * The staff member's email. It will also be used as their username for login.
     * Must be a valid email format and cannot be blank.
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email format")
    @Size(max = 100)
    private String email;

    /**
     * The initial password for the new staff account.
     * Required when creating a new staff member.
     */
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;

    /**
     * The full name of the staff member.
     */
    @NotBlank(message = "Full name is required")
    @Size(max = 100)
    private String fullName;

    /**
     * The phone number of the staff member.
     * Must match a valid Vietnamese phone number format.
     */
    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^(0[3|5|7|8|9])([0-9]{8})$",
            message = "Invalid phone number format."
    )
    private String phone;

    /**
     * The address of the staff member. This field is optional.
     */
    private String address;
}