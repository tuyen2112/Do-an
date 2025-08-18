package com.greenacademy.doan.model.response;

import com.greenacademy.doan.domain.Staff;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * DTO for returning detailed information about a Staff member to the client.
 * This combines information from both the Staff and Profile entities.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StaffResponse {

    private Integer staffId;
    private Integer profileId;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private Instant createdAt;
    private Instant updatedAt;

    /**
     * A static factory method to convert a Staff entity to its DTO representation.
     *
     * @param staff The Staff entity from the database.
     * @return A StaffResponse object containing public-facing information.
     */
    public static StaffResponse fromEntity(Staff staff) {
        if (staff == null) {
            return null;
        }

        // The Profile object associated with the Staff is required.
        if (staff.getProfile() == null) {
            // You can either throw an exception or handle it gracefully.
            // For a response, returning null or an empty object might be acceptable.
            return null;
        }

        return StaffResponse.builder()
                .staffId(staff.getId())
                .profileId(staff.getProfile().getId())
                .fullName(staff.getProfile().getFullName())
                .email(staff.getProfile().getEmail())
                .phone(staff.getProfile().getPhone())
                .address(staff.getProfile().getAddress())
                .createdAt(staff.getCreatedAt())
                .updatedAt(staff.getUpdatedAt())
                .build();
    }
}