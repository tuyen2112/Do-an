package com.greenacademy.doan.api;

import com.greenacademy.doan.model.request.ServiceRequest;
import com.greenacademy.doan.model.response.ServiceResponse;
import com.greenacademy.doan.service.ServiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller chịu trách nhiệm xử lý các request liên quan đến Dịch vụ (Service).
 */
@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class ServiceController {

    private final ServiceService serviceService;

    /**
     * Lấy danh sách tất cả các dịch vụ, có hỗ trợ phân trang.
     * Endpoint này công khai cho tất cả mọi người.
     */
    @GetMapping
    public ResponseEntity<Page<ServiceResponse>> getAllServices(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer priceMin,
            @RequestParam(required = false) Integer priceMax,
            @RequestParam(required = false) Integer durationMin,
            @RequestParam(required = false) Integer durationMax,
            Pageable pageable) {
        // Nếu có tham số tìm kiếm thì gọi search, nếu không thì lấy tất cả
        boolean hasSearch = name != null || priceMin != null || priceMax != null || durationMin != null || durationMax != null;
        Page<ServiceResponse> servicesPage = hasSearch
                ? serviceService.searchServices(name, priceMin, priceMax, durationMin, durationMax, pageable)
                : serviceService.getAllServices(pageable);
        return ResponseEntity.ok(servicesPage);
    }

    /**
     * Lấy thông tin chi tiết của một dịch vụ theo ID.
     * Endpoint này công khai cho tất cả mọi người.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ServiceResponse> getServiceById(@PathVariable Integer id) {
        ServiceResponse serviceResponse = serviceService.getServiceById(id);
        return ResponseEntity.ok(serviceResponse);
    }

    /**
     * Tạo một dịch vụ mới.
     * Endpoint này chỉ dành cho người dùng có vai trò 'admin'.
     */
    @PostMapping
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<ServiceResponse> createService(@Valid @RequestBody ServiceRequest request) {
        ServiceResponse newService = serviceService.createService(request);
        return new ResponseEntity<>(newService, HttpStatus.CREATED);
    }

    /**
     * Cập nhật thông tin một dịch vụ đã có.
     * Endpoint này chỉ dành cho người dùng có vai trò 'admin'.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<ServiceResponse> updateService(@PathVariable Integer id, @Valid @RequestBody ServiceRequest request) {
        ServiceResponse updatedService = serviceService.updateService(id, request);
        return ResponseEntity.ok(updatedService);
    }

    /**
     * Xóa một dịch vụ.
     * Endpoint này chỉ dành cho người dùng có vai trò 'admin'.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Void> deleteService(@PathVariable Integer id) {
        serviceService.deleteService(id);
        return ResponseEntity.noContent().build(); // Trả về status 204 No Content
    }
}