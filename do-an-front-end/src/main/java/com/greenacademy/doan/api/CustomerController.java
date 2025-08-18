package com.greenacademy.doan.api;

import com.greenacademy.doan.model.request.CustomerUpdateRequest;
import com.greenacademy.doan.model.response.CustomerResponse;
import com.greenacademy.doan.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    /**
     * Lấy danh sách khách hàng (phân trang).
     * Yêu cầu quyền admin hoặc staff.
     */
    @GetMapping
    @PreAuthorize("hasAnyAuthority('admin', 'staff')")
    public ResponseEntity<Page<CustomerResponse>> getAllCustomers(Pageable pageable) {
        return ResponseEntity.ok(customerService.getAllCustomers(pageable));
    }

    /**
     * Lấy chi tiết một khách hàng.
     * Yêu cầu quyền admin hoặc staff.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('admin', 'staff')")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable Integer id) {
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    /**
     * Cập nhật thông tin khách hàng.
     * Yêu cầu quyền admin.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<CustomerResponse> updateCustomer(@PathVariable Integer id, @Valid @RequestBody CustomerUpdateRequest request) {
        return ResponseEntity.ok(customerService.updateCustomer(id, request));
    }

    /**
     * Xóa một khách hàng (và profile liên quan).
     * Yêu cầu quyền admin.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Integer id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
}