package com.greenacademy.doan.api;

import com.greenacademy.doan.model.request.CustomerTierRequest;
import com.greenacademy.doan.model.response.CustomerTierResponse;
import com.greenacademy.doan.service.CustomerTierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for viewing and managing Customer Tiers.
 */
@RestController
@RequestMapping("/api/customer-tiers")
@RequiredArgsConstructor
public class CustomerTierController {

    private final CustomerTierService tierService;

    /**
     * Get a list of all customer tiers, sorted by minimum points.
     * This endpoint is public for users to see loyalty program benefits.
     * GET /api/customer-tiers
     */
    @GetMapping
    public ResponseEntity<List<CustomerTierResponse>> getAllTiers() {
        return ResponseEntity.ok(tierService.getAllTiers());
    }

    /**
     * Get the details of a single tier by its ID.
     * This endpoint is public.
     * GET /api/customer-tiers/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<CustomerTierResponse> getTierById(@PathVariable Integer id) {
        return ResponseEntity.ok(tierService.getTierById(id));
    }

    /**
     * Create a new customer tier.
     * Requires 'admin' authority.
     * POST /api/customer-tiers
     */
    @PostMapping
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<CustomerTierResponse> createTier(@Valid @RequestBody CustomerTierRequest request) {
        return new ResponseEntity<>(tierService.createTier(request), HttpStatus.CREATED);
    }

    /**
     * Update an existing customer tier.
     * Requires 'admin' authority.
     * PUT /api/customer-tiers/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<CustomerTierResponse> updateTier(@PathVariable Integer id, @Valid @RequestBody CustomerTierRequest request) {
        return ResponseEntity.ok(tierService.updateTier(id, request));
    }

    /**
     * Delete a customer tier.
     * Requires 'admin' authority.
     * DELETE /api/customer-tiers/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Void> deleteTier(@PathVariable Integer id) {
        tierService.deleteTier(id);
        return ResponseEntity.noContent().build();
    }
}