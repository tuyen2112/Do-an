package com.greenacademy.doan.service;

import com.greenacademy.doan.model.request.ProductRequest;
import com.greenacademy.doan.model.response.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {

    /**
     * Lấy danh sách tất cả sản phẩm có phân trang.
     * @param pageable Đối tượng phân trang.
     * @return Một trang các sản phẩm.
     */
    Page<ProductResponse> getAllProducts(Pageable pageable);

    /**
     * Lấy danh sách tất cả sản phẩm có phân trang cho admin.
     * @param pageable Đối tượng phân trang.
     * @return Một trang các sản phẩm.
     */
    Page<ProductResponse> getAllProductsForAdmin(Pageable pageable);

    /**
     * Lấy chi tiết một sản phẩm theo ID.
     * @param id ID của sản phẩm.
     * @return Chi tiết sản phẩm.
     */
    ProductResponse getProductById(Integer id);

    /**
     * Tạo một sản phẩm mới.
     * @param request DTO chứa thông tin sản phẩm mới.
     * @return Chi tiết sản phẩm vừa tạo.
     */
    ProductResponse createProduct(ProductRequest request);

    /**
     * Cập nhật thông tin một sản phẩm đã có.
     * @param id ID của sản phẩm cần cập nhật.
     * @param request DTO chứa thông tin cập nhật.
     * @return Chi tiết sản phẩm sau khi cập nhật.
     */
    ProductResponse updateProduct(Integer id, ProductRequest request);

    /**
     * Xóa một sản phẩm theo ID.
     * @param id ID của sản phẩm cần xóa.
     */
    void deleteProduct(Integer id);

    Page<ProductResponse> getPublicProducts(Pageable pageable);

    /**
     * Toggle trạng thái isActive của sản phẩm.
     * @param id ID của sản phẩm.
     * @return Chi tiết sản phẩm sau khi toggle.
     */
    ProductResponse toggleProductStatus(Integer id);

    /**
     * Tìm kiếm sản phẩm chỉ theo tên (case-insensitive, partial match).
     * @param name Tên sản phẩm cần tìm kiếm.
     * @param pageable Đối tượng phân trang.
     * @return Một trang các sản phẩm phù hợp.
     */
    Page<ProductResponse> searchProducts(String name, Pageable pageable);
}