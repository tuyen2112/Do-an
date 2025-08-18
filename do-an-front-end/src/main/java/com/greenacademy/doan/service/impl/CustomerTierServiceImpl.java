package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.domain.CustomerTier;
import com.greenacademy.doan.exception.ResourceNotFoundException;
import com.greenacademy.doan.model.request.CustomerTierRequest;
import com.greenacademy.doan.model.response.CustomerTierResponse;
import com.greenacademy.doan.repository.CustomerTierRepository;
import com.greenacademy.doan.service.CustomerTierService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerTierServiceImpl implements CustomerTierService {

    private final CustomerTierRepository tierRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CustomerTierResponse> getAllTiers() {
        return tierRepository.findAll(Sort.by(Sort.Direction.ASC, "minPoints")).stream()
                .map(CustomerTierResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerTierResponse getTierById(Integer id) {
        return tierRepository.findById(id)
                .map(CustomerTierResponse::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException("Customer Tier not found with id: " + id));
    }

    @Override
    @Transactional
    public CustomerTierResponse createTier(CustomerTierRequest request) {
        CustomerTier tier = new CustomerTier();
        tier.setTierName(request.getTierName());
        tier.setMinPoints(request.getMinPoints());
        tier.setDiscountPercent(request.getDiscountPercent());

        CustomerTier savedTier = tierRepository.save(tier);
        return CustomerTierResponse.fromEntity(savedTier);
    }

    @Override
    @Transactional
    public CustomerTierResponse updateTier(Integer id, CustomerTierRequest request) {
        CustomerTier tier = tierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer Tier not found with id: " + id));

        tier.setTierName(request.getTierName());
        tier.setMinPoints(request.getMinPoints());
        tier.setDiscountPercent(request.getDiscountPercent());

        CustomerTier updatedTier = tierRepository.save(tier);
        return CustomerTierResponse.fromEntity(updatedTier);
    }

    @Override
    @Transactional
    public void deleteTier(Integer id) {
        if (!tierRepository.existsById(id)) {
            throw new ResourceNotFoundException("Customer Tier not found with id: " + id);
        }
        tierRepository.deleteById(id);
    }
}