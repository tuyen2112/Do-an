package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.config.aop.Auditable;
import com.greenacademy.doan.domain.Product;
import com.greenacademy.doan.domain.ProductVariant;
import com.greenacademy.doan.exception.ResourceNotFoundException;
import com.greenacademy.doan.model.request.ProductRequest;
import com.greenacademy.doan.model.request.ProductVariantRequest;
import com.greenacademy.doan.model.response.ProductResponse;
import com.greenacademy.doan.repository.ProductRepository;
import com.greenacademy.doan.repository.ProductVariantRepository;
import com.greenacademy.doan.service.ProductService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;


@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        // Hàm cho ADMIN: trả về tất cả sản phẩm (cả isActive = true và false)
        return productRepository.findAll(pageable)
                .map(ProductResponse::fromEntity);
    }

    @Override
    public ProductResponse getProductById(Integer id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return ProductResponse.fromEntity(product);
    }

    @Override
    @Transactional
    @Auditable(action = "CREATE_PRODUCT")
    public ProductResponse createProduct(ProductRequest request) {
        Product product = new Product();
        product.setProductName(request.getProductName());
        product.setBrands(request.getBrands());
        product.setCategory(request.getCategory());
        product.setDescription(request.getDescription());
        product.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);

        // Lưu product trước để có ID
        product = productRepository.save(product);

        // Xử lý variants
        if (request.getVariants() != null && !request.getVariants().isEmpty()) {
            for (ProductVariantRequest variantRequest : request.getVariants()) {
                ProductVariant variant = new ProductVariant();
                variant.setProduct(product);
                variant.setColor(variantRequest.getColor());
                variant.setSku(variantRequest.getSku());
                variant.setImageUrl(variantRequest.getImageUrl());
                variant.setStock(variantRequest.getStock());
                variant.setExpiryDate(variantRequest.getExpiryDate());
                variant.setNetWeight(variantRequest.getNetWeight());
                variant.setPrice(variantRequest.getPrice());
                product.getVariants().add(variant);
            }
        }

        Product savedProduct = productRepository.save(product);
        return ProductResponse.fromEntity(savedProduct);
    }

    @Override
    @Transactional
    @Auditable(action = "UPDATE_PRODUCT")
    public ProductResponse updateProduct(Integer id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        // Cập nhật thông tin cơ bản của sản phẩm nếu có giá trị mới
        if (request.getProductName() != null) {
            product.setProductName(request.getProductName());
        }
        if (request.getBrands() != null) {
            product.setBrands(request.getBrands());
        }
        if (request.getCategory() != null) {
            product.setCategory(request.getCategory());
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }
        if (request.getIsActive() != null) {
            product.setIsActive(request.getIsActive());
        }

        // Xử lý cập nhật variants
        if (request.getVariants() != null) {
            // Xóa tất cả variants cũ
            productVariantRepository.deleteAllByProductIdNative(product.getId());
            entityManager.flush();
            entityManager.clear(); // Xóa cache Hibernate

            // Lấy lại product từ DB
            product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
            product.getVariants().clear();

            // Thêm variants mới
            for (ProductVariantRequest variantRequest : request.getVariants()) {
                ProductVariant variant = new ProductVariant();
                variant.setProduct(product);
                variant.setColor(variantRequest.getColor());
                variant.setSku(variantRequest.getSku());
                variant.setImageUrl(variantRequest.getImageUrl());
                variant.setStock(variantRequest.getStock());
                variant.setExpiryDate(variantRequest.getExpiryDate());
                variant.setNetWeight(variantRequest.getNetWeight());
                    variant.setPrice(variantRequest.getPrice());
                
                product.getVariants().add(variant);
            }
        }

        Product updatedProduct = productRepository.save(product);
        return ProductResponse.fromEntity(updatedProduct);
    }

    @Override
    @Transactional
    @Auditable(action = "DELETE_PRODUCT")
    public void deleteProduct(Integer id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    @Override
    public Page<ProductResponse> getAllProductsForAdmin(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(ProductResponse::fromEntity);
    }

    @Override
    public Page<ProductResponse> getPublicProducts(Pageable pageable) {
        // Hàm cho USER: chỉ trả về sản phẩm đang hoạt động (isActive = true)
        return productRepository.findByIsActiveTrue(pageable)
                .map(ProductResponse::fromEntity);
    }

    @Override
    @Transactional
    public ProductResponse toggleProductStatus(Integer id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        // Đảo trạng thái: nếu null hoặc true thì chuyển thành false, nếu false thì chuyển thành true
        boolean newStatus = !Boolean.TRUE.equals(product.getIsActive());
        product.setIsActive(newStatus);
        Product savedProduct = productRepository.save(product);
        return ProductResponse.fromEntity(savedProduct);
    }

    /**
     * Tìm kiếm sản phẩm chỉ theo tên (case-insensitive, partial match).
     */
    @Override
    public Page<ProductResponse> searchProducts(String name, Pageable pageable) {
        return productRepository
            .findByProductNameContainingIgnoreCase(name, pageable)
            .map(ProductResponse::fromEntity);
    }

}