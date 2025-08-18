package com.greenacademy.doan.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerSimpleResponse {
    private Integer customerId;
    private String name;
    private String email;
} 