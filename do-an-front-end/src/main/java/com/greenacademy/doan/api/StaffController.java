package com.greenacademy.doan.api;

import com.greenacademy.doan.model.request.StaffRequest;
import com.greenacademy.doan.model.response.StaffResponse;
import com.greenacademy.doan.service.StaffService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for handling requests related to Staff members.
 * Includes public endpoints for viewing and admin-only endpoints for management.
 */
@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;

    // =============== PUBLIC ENDPOINTS ===============

    /**
     * Get a paginated list of all staff members.
     * This endpoint is public for customers to browse.
     * GET /api/staff
     */
    @GetMapping
    public ResponseEntity<Page<StaffResponse>> getAllStaff(Pageable pageable) {
        return ResponseEntity.ok(staffService.getAllStaff(pageable));
    }

    /**
     * Get the details of a single staff member by their ID.
     * This endpoint is public.
     * GET /api/staff/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<StaffResponse> getStaffById(@PathVariable Integer id) {
        return ResponseEntity.ok(staffService.getStaffById(id));
    }

    // =============== ADMIN-ONLY ENDPOINTS ===============

    /**
     * Create a new staff account.
     * This involves creating a new profile with the 'staff' role.
     * Requires 'admin' authority.
     * POST /api/staff
     */
    @PostMapping
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<StaffResponse> createStaff(@Valid @RequestBody StaffRequest request) {
        return new ResponseEntity<>(staffService.createStaff(request), HttpStatus.CREATED);
    }

    /**
     * Update an existing staff member's information.
     * Requires 'admin' authority.
     * PUT /api/staff/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<StaffResponse> updateStaff(@PathVariable Integer id, @Valid @RequestBody StaffRequest request) {
        return ResponseEntity.ok(staffService.updateStaff(id, request));
    }

    /**
     * Delete a staff member's account.
     * This will also delete their associated profile.
     * Requires 'admin' authority.
     * DELETE /api/staff/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Void> deleteStaff(@PathVariable Integer id) {
        staffService.deleteStaff(id);
        return ResponseEntity.noContent().build();
    }
}