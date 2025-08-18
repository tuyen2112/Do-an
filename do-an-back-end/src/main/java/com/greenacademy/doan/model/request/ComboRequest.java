package com.greenacademy.doan.model.request;

import com.greenacademy.doan.domain.Combo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for creating or updating a Combo Package.
 * It contains the combo's main details and a list of its constituent items.
 */
@Data
public class ComboRequest {

    @NotBlank(message = "Combo name is required")
    private String name;

    private String description;

    private String imageUrl;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", message = "Price must be non-negative")
    private BigDecimal price;

    private Boolean isActive;

    /**
     * A list of items included in the combo.
     * The list cannot be empty, and each item within it will be validated.
     */
    @NotEmpty(message = "A combo must have at least one item")
    @Valid // This annotation cascades validation to the objects inside the list
    private List<ComboItemRequest> items;
}