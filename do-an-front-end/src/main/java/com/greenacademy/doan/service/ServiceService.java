package com.greenacademy.doan.service;

import com.greenacademy.doan.model.request.ServiceRequest;
import com.greenacademy.doan.model.response.ServiceResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Interface định nghĩa các dịch vụ liên quan đến quản lý Dịch vụ makeup.
 */
public interface ServiceService {

    /**
     * Lấy danh sách tất cả các dịch vụ, có hỗ trợ phân trang.
     * @param pageable Đối tượng phân trang.
     * @return Một trang chứa các dịch vụ.
     */
    Page<ServiceResponse> getAllServices(Pageable pageable);

    // Tìm kiếm dịch vụ theo tên, giá, thời gian
    Page<ServiceResponse> searchServices(String name, Integer priceMin, Integer priceMax, Integer durationMin, Integer durationMax, Pageable pageable);

    /**
     * Lấy thông tin chi tiết của một dịch vụ theo ID.
     * @param id ID của dịch vụ.
     * @return DTO chứa thông tin chi tiết của dịch vụ.
     */
    ServiceResponse getServiceById(Integer id);

    /**
     * Tạo một dịch vụ mới.
     * @param request DTO chứa thông tin dịch vụ mới.
     * @return DTO của dịch vụ vừa được tạo.
     */
    ServiceResponse createService(ServiceRequest request);

    /**
     * Cập nhật thông tin của một dịch vụ đã có.
     * @param id ID của dịch vụ cần cập nhật.
     * @param request DTO chứa thông tin mới.
     * @return DTO của dịch vụ sau khi đã cập nhật.
     */
    ServiceResponse updateService(Integer id, ServiceRequest request);

    /**
     * Xóa một dịch vụ theo ID.
     * @param id ID của dịch vụ cần xóa.
     */
    void deleteService(Integer id);
}