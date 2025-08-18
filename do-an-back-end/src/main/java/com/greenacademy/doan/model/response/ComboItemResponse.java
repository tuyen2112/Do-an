package com.greenacademy.doan.model.response;

import com.greenacademy.doan.domain.ComboItem;
import com.greenacademy.doan.domain.Product;
import com.greenacademy.doan.domain.Service;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * DTO đại diện cho một mục duy nhất trong một gói combo.
 * Cung cấp một cấu trúc thống nhất cho cả sản phẩm và dịch vụ.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComboItemResponse {
    private Integer comboItemId;
    private Integer itemId;
    private String itemName;
    private String itemType;
    private int quantity;
    private Integer variantId;
    private String variantColor;
    private String variantNetWeight;
    private String variantExpiryDate;

    public static ComboItemResponse fromEntity(ComboItem comboItem) {
        if (comboItem == null) {
            return null;
        }

        Integer id = null;
        String name = null;
        String type = null;
        Integer variantId = null;
        String variantColor = null;
        String variantNetWeight = null;
        String variantExpiryDate = null;

        Product product = comboItem.getProduct();
        Service service = comboItem.getService();

        if (product != null) {
            id = product.getId();
            name = product.getProductName();
            type = "PRODUCT";
            // Kiểm tra nếu có ProductVariant
            if (comboItem.getProductVariant() != null) {
                variantId = comboItem.getProductVariant().getId();
                variantColor = comboItem.getProductVariant().getColor();
                variantNetWeight = comboItem.getProductVariant().getNetWeight();
                // Chuyển LocalDate sang String
                LocalDate expiryDate = comboItem.getProductVariant().getExpiryDate();
                if (expiryDate != null) {
                    variantExpiryDate = expiryDate.format(DateTimeFormatter.ISO_LOCAL_DATE); // Định dạng yyyy-MM-dd
                }
            }
        } else if (service != null) {
            id = service.getId();
            name = service.getServiceName();
            type = "SERVICE";
        }

        return ComboItemResponse.builder()
                .comboItemId(comboItem.getId())
                .itemId(id)
                .itemName(name)
                .itemType(type)
                .quantity(comboItem.getQuantity())
                .variantId(variantId)
                .variantColor(variantColor)
                .variantNetWeight(variantNetWeight)
                .variantExpiryDate(variantExpiryDate)
                .build();
    }
}