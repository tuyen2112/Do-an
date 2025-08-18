package com.greenacademy.doan.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO (Data Transfer Object) for handling user login requests.
 * It contains the credentials required for authentication.
 */
@Data
public class LoginRequest {

    /**
     * The username of the user attempting to log in.
     * Cannot be null or empty.
     */
    @NotBlank(message = "Username cannot be blank")
    private String username;

    /**
     * The password of the user.
     * Cannot be null or empty.
     */
    @NotBlank(message = "Password cannot be blank")
    private String password;
}