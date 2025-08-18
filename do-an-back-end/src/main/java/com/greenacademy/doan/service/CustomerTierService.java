package com.greenacademy.doan.service;

import com.greenacademy.doan.model.request.CustomerTierRequest;
import com.greenacademy.doan.model.response.CustomerTierResponse;
import java.util.List;

public interface CustomerTierService {
    List<CustomerTierResponse> getAllTiers();
    CustomerTierResponse getTierById(Integer id);
    CustomerTierResponse createTier(CustomerTierRequest request);
    CustomerTierResponse updateTier(Integer id, CustomerTierRequest request);
    void deleteTier(Integer id);
}