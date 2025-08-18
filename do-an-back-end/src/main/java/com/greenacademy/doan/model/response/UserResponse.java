package com.greenacademy.doan.model.response;

import com.greenacademy.doan.domain.Profile;
import lombok.Builder;
import lombok.Data;
import java.time.Instant; // <-- SỬ DỤNG INSTANT

@Data
@Builder
public class UserResponse {
    private Integer profileId;
    private String username;
    private String email;
    private String fullName;
    private String phone;
    private String role;
    private String passwordHash;
    private String address;
    private Instant createdAt; // <-- SỬA LẠI THÀNH INSTANT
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