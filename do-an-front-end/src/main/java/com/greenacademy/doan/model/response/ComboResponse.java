package com.greenacademy.doan.model.response;

import com.greenacademy.doan.domain.Combo;
import com.greenacademy.doan.domain.ComboItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant; // Giả sử bạn có trường này
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComboResponse {

    private Integer comboId;
    private String name;
    private String description;
    private String imageUrl;
    private BigDecimal price;
    private boolean isActive;
    // Thêm các trường khác nếu có trong Entity của bạn, vd:
    // private Instant validUntil;
    // private int usedCount;
    private List<ComboItemResponse> items;

    public static ComboResponse fromEntity(Combo combo) {
        if (combo == null) {
            return null;
        }

        // SỬA LỖI: Gọi đúng tên getter là getItems()
        List<ComboItemResponse> itemResponses = (combo.getItems() != null)
                ? combo.getItems().stream()
                .map(ComboItemResponse::fromEntity)
                .collect(Collectors.toList())
                : Collections.emptyList();

        return ComboResponse.builder()
                // SỬA LỖI: Getter cho 'comboId' là getComboId()
                .comboId(combo.getId())
                .name(combo.getName())
                .description(combo.getDescription())
                .imageUrl(combo.getImageUrl())
                .price(combo.getPrice())
                .isActive(combo.getIsActive())
                .items(itemResponses)
                .build();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ComboItemResponse {
        private Integer itemId;
        private String itemName;
        private String itemType;
        private int quantity;
        private Integer variantId;
        private String variantName;
        private String variantColor;
        private String variantNetWeight;
        private String variantExpiryDate;

        public static ComboItemResponse fromEntity(ComboItem comboItem) {
            // ... (Phần logic trong đây đã đúng, nhưng cần getter của Product và Service cũng phải đúng)

            Integer id = null;
            String name = null;
            String type = null;
            Integer variantId = null;
            String variantName = null;
            String variantColor = null;
            String variantNetWeight = null;
            String variantExpiryDate = null;

            if (comboItem.getProduct() != null) {
                // SỬA LỖI: Getter cho 'productId' trong Product là getProductId()
                id = comboItem.getProduct().getId();
                name = comboItem.getProduct().getProductName();
                type = "PRODUCT";
                
                // Thêm thông tin biến thể nếu có
                if (comboItem.getProductVariant() != null) {
                    variantId = comboItem.getProductVariant().getId();
                    variantName = comboItem.getProductVariant().getColor(); // Sử dụng color làm tên biến thể
                    variantColor = comboItem.getProductVariant().getColor();
                    variantNetWeight = comboItem.getProductVariant().getNetWeight();
                    if (comboItem.getProductVariant().getExpiryDate() != null) {
                        variantExpiryDate = comboItem.getProductVariant().getExpiryDate().toString();
                    }
                }
            } else if (comboItem.getService() != null) {
                // SỬA LỖI: Getter cho 'serviceId' trong Service là getServiceId()
                id = comboItem.getService().getId();
                name = comboItem.getService().getServiceName();
                type = "SERVICE";
            }

            return ComboItemResponse.builder()
                    .itemId(id)
                    .itemName(name)
                    .itemType(type)
                    .quantity(comboItem.getQuantity())
                    .variantId(variantId)
                    .variantName(variantName)
                    .variantColor(variantColor)
                    .variantNetWeight(variantNetWeight)
                    .variantExpiryDate(variantExpiryDate)
                    .build();
        }
    }
}