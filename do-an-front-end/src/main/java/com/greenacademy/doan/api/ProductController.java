package com.greenacademy.doan.api;

import com.greenacademy.doan.model.request.ProductRequest;
import com.greenacademy.doan.model.response.ProductResponse;
import com.greenacademy.doan.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // --- ENDPOINTS CÔNG KHAI (CHO NGƯỜI DÙNG) ---
    @GetMapping("/public")
    public ResponseEntity<Page<ProductResponse>> getPublicProducts(Pageable pageable) {
        // Endpoint cho người dùng: chỉ xem sản phẩm đang hoạt động (isActive = true)
        return ResponseEntity.ok(productService.getPublicProducts(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Integer id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    // --- ENDPOINTS QUẢN TRỊ (ADMIN ONLY) ---

    @GetMapping
    public ResponseEntity<Page<ProductResponse>> getAllProducts(Pageable pageable) {
        // Endpoint cho admin: xem tất cả sản phẩm (cả isActive = true và false)
        return ResponseEntity.ok(productService.getAllProducts(pageable));
    }

    /**
     * Tìm kiếm sản phẩm chỉ theo tên
     */
    @GetMapping("/search")
    public ResponseEntity<Page<ProductResponse>> searchProducts(
            @RequestParam String name,
            Pageable pageable) {
        return ResponseEntity.ok(productService.searchProducts(name, pageable));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        return new ResponseEntity<>(productService.createProduct(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Integer id, @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Integer id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/admin")
    public ResponseEntity<Page<ProductResponse>> getAllProductsForAdmin(Pageable pageable) {
        return ResponseEntity.ok(productService.getAllProductsForAdmin(pageable));
    }

    // Endpoint riêng để toggle trạng thái
    @PutMapping("/{id}/toggle")
    public ResponseEntity<ProductResponse> toggleProductStatus(@PathVariable Integer id) {
        return ResponseEntity.ok(productService.toggleProductStatus(id));
    }

}