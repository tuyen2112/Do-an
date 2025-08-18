package com.greenacademy.doan.model.response;

import com.greenacademy.doan.domain.Service;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO (Data Transfer Object) for returning service information to the client.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceResponse {

    private Integer serviceId;
    private String serviceName;
    private String description;
    private String imageUrl;
    private BigDecimal price;
    private int duration;
    private String sku;

    /**
     * A static factory method to convert a Service entity to a ServiceResponse DTO.
     *
     * @param service The Service entity from the database.
     * @return A ServiceResponse object containing client-safe data.
     */
    public static ServiceResponse fromEntity(Service service) {
        if (service == null) return null;
        return ServiceResponse.builder()
                .serviceId(service.getId())
                .serviceName(service.getServiceName() != null ? service.getServiceName() : "")
                .description(service.getDescription())
                .imageUrl(service.getImageUrl())
                .price(service.getPrice() != null ? service.getPrice() : java.math.BigDecimal.ZERO)
                .duration(service.getDuration() != null ? service.getDuration() : 0)
                .sku(service.getSku())
                .build();
    }
}