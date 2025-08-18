package com.greenacademy.doan.model.response;

import com.greenacademy.doan.domain.Profile;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Integer profileId;
    private String username;
    private String email;
    private String fullName;
    private String phone;
    private String role;
    private String passwordHash;
    private String address;
    private Instant createdAt;
    private Instant updatedAt;

    public static UserResponse fromEntity(Profile profile) {
        if (profile == null) return null;

        return UserResponse.builder()
                .profileId(profile.getId())
                .username(profile.getUsername())
                .email(profile.getEmail())
                .fullName(profile.getFullName())
                .phone(profile.getPhone())
                .role(profile.getRole().name())
                .passwordHash(profile.getPasswordHash())
                .address(profile.getAddress())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }
}