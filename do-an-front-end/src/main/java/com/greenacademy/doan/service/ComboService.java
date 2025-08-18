package com.greenacademy.doan.service;

import com.greenacademy.doan.model.request.ComboRequest;
import com.greenacademy.doan.model.response.ComboResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ComboService {

    /**
     * Get a paginated list of all combos.
     */
    Page<ComboResponse> getAllCombos(Pageable pageable);

    /**
     * Create a new combo.
     */
    ComboResponse createCombo(ComboRequest request);


    // --- ADD THE MISSING METHODS HERE ---

    /**
     * Get the details of a single combo by its ID.
     * @param id The ID of the combo to find.
     * @return A DTO with the combo's details.
     */
    ComboResponse getComboById(Integer id);

    /**
     * Update an existing combo.
     * @param id The ID of the combo to update.
     * @param request A DTO with the new information.
     * @return A DTO with the updated combo's details.
     */
    ComboResponse updateCombo(Integer id, ComboRequest request);

    /**
     * Delete a combo by its ID.
     * @param id The ID of the combo to delete.
     */
    void deleteCombo(Integer id);
}