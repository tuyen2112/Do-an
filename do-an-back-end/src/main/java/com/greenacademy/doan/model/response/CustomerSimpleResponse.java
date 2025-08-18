package com.greenacademy.doan.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CustomerSimpleResponse {
    private Integer customerId;
    private String name;
    private String email;
}