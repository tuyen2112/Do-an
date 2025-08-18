package com.greenacademy.doan.model.response;

import com.greenacademy.doan.domain.ComboItem;
import com.greenacademy.doan.domain.Product;
import com.greenacademy.doan.domain.Service;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    private Integer itemId; // ID của sản phẩm hoặc dịch vụ
    private String itemName;
    private String itemType; // "PRODUCT" hoặc "SERVICE"
    private int quantity;

    /**
     * Phương thức tĩnh để chuyển đổi từ thực thể ComboItem sang DTO.
     *
     * @param comboItem Thực thể ComboItem từ cơ sở dữ liệu.
     * @return Một đối tượng ComboItemResponse.
     */
    public static ComboItemResponse fromEntity(ComboItem comboItem) {
        if (comboItem == null) {
            return null;
        }

        Integer id = null;
        String name = null;
        String type = null;

        Product product = comboItem.getProduct();
        Service service = comboItem.getService();

        // Kiểm tra xem item là Product hay Service để lấy đúng thông tin
        if (product != null) {
            // SỬA LỖI: Getter cho 'productId' trong Product là getProductId()
            id = product.getId();
            name = product.getProductName();
            type = "PRODUCT";
        } else if (service != null) {
            // SỬA LỖI: Getter cho 'serviceId' trong Service là getServiceId()
            id = service.getId();
            name = service.getServiceName();
            type = "SERVICE";
        }

        return ComboItemResponse.builder()
                // SỬA LỖI: Getter cho 'comboItemId' trong ComboItem là getComboItemId()
                .comboItemId(comboItem.getId())
                .itemId(id)
                .itemName(name)
                .itemType(type)
                .quantity(comboItem.getQuantity())
                .build();
    }
}