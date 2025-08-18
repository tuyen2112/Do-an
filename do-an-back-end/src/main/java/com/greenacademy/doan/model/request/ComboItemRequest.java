package com.greenacademy.doan.model.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO representing a single item within a combo package creation/update request.
 * Each item can be either a product or a service.
 */
@Data
public class ComboItemRequest {

    /**
     * The ID of the product. This should be null if the item is a service.
     */
    private Integer productId;

    /**
     * The ID of the service. This should be null if the item is a product.
     */
    private Integer serviceId;

    /**
     * The ID of the product variant. This should be set if the item is a product with variant.
     */
    private Integer variantId;

    /**
     * The quantity of this product/service included in ONE combo package.
     * Must be at least 1.
     */
    @NotNull(message = "Item quantity is required")
    @Min(value = 1, message = "Item quantity must be at least 1")
    private Integer quantity;

    // Note: The business logic to ensure that EXACTLY ONE of (productId, serviceId)
    // is provided will be handled in the ComboServiceImpl.
}