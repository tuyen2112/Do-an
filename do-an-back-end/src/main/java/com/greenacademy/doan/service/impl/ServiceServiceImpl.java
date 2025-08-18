package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.domain.Service;
import com.greenacademy.doan.exception.ResourceNotFoundException;
import com.greenacademy.doan.model.request.ServiceRequest;
import com.greenacademy.doan.model.response.ServiceResponse;
import com.greenacademy.doan.repository.ServiceRepository;
import com.greenacademy.doan.service.ServiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class ServiceServiceImpl implements ServiceService {

    private final ServiceRepository serviceRepository;

    @Override
    public Page<ServiceResponse> getAllServices(Pageable pageable) {
        return serviceRepository.findAll(pageable)
                .map(ServiceResponse::fromEntity);
    }

    @Override
    public Page<ServiceResponse> searchServices(String name, Integer priceMin, Integer priceMax, Integer durationMin, Integer durationMax, Pageable pageable) {
        // Giá trị mặc định nếu không truyền
        String searchName = name != null ? name : "";
        int minPrice = priceMin != null ? priceMin : 0;
        int maxPrice = priceMax != null ? priceMax : Integer.MAX_VALUE;
        int minDuration = durationMin != null ? durationMin : 0;
        int maxDuration = durationMax != null ? durationMax : Integer.MAX_VALUE;
        return serviceRepository.findByServiceNameContainingIgnoreCaseAndPriceBetweenAndDurationBetween(
                searchName, minPrice, maxPrice, minDuration, maxDuration, pageable
        ).map(ServiceResponse::fromEntity);
    }

    @Override
    public ServiceResponse getServiceById(Integer id) {
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + id));
        return ServiceResponse.fromEntity(service);
    }

    @Override
    @Transactional
    public ServiceResponse createService(ServiceRequest request) {
        Service service = new Service();
        // Ánh xạ từ Request DTO sang Entity
        service.setServiceName(request.getServiceName());
        service.setDescription(request.getDescription());
        service.setImageUrl(request.getImageUrl());
        service.setPrice(request.getPrice());
        service.setDuration(request.getDuration());
        service.setSku(request.getSku());

        Service savedService = serviceRepository.save(service);
        return ServiceResponse.fromEntity(savedService);
    }

    @Override
    @Transactional
    public ServiceResponse updateService(Integer id, ServiceRequest request) {
        // 1. Tìm dịch vụ đã có
        Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + id));

        // 2. Cập nhật các trường
        service.setServiceName(request.getServiceName());
        service.setDescription(request.getDescription());
        service.setImageUrl(request.getImageUrl());
        service.setPrice(request.getPrice());
        service.setDuration(request.getDuration());
        service.setSku(request.getSku());

        Service updatedService = serviceRepository.save(service);
        return ServiceResponse.fromEntity(updatedService);
    }

    @Override
    @Transactional
    public void deleteService(Integer id) {
        // Kiểm tra sự tồn tại trước khi xóa
        if (!serviceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Service not found with id: " + id);
        }
        serviceRepository.deleteById(id);
    }
}