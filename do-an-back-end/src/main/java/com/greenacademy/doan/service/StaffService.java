package com.greenacademy.doan.service;

import com.greenacademy.doan.model.request.StaffRequest;
import com.greenacademy.doan.model.response.StaffResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Interface for services related to Staff management.
 */
public interface StaffService {

    /**
     * Gets a paginated list of all staff members.
     */
    Page<StaffResponse> getAllStaff(Pageable pageable);

    /**
     * Gets the details of a single staff member by their ID.
     */
    StaffResponse getStaffById(Integer id);

    /**
     * Creates a new staff account, including their profile.
     */
    StaffResponse createStaff(StaffRequest request);

    /**
     * Updates an existing staff member's information.
     */
    StaffResponse updateStaff(Integer id, StaffRequest request);

    /**
     * Deletes a staff member's account and their associated profile.
     */
    void deleteStaff(Integer id);
}