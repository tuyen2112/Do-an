package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.domain.Combo;
import com.greenacademy.doan.domain.ComboItem;
import com.greenacademy.doan.domain.Product;
import com.greenacademy.doan.domain.ProductVariant;
import com.greenacademy.doan.exception.ResourceNotFoundException;
import com.greenacademy.doan.model.request.ComboRequest;
import com.greenacademy.doan.model.response.ComboResponse;
import com.greenacademy.doan.repository.ComboRepository;
import com.greenacademy.doan.repository.ProductRepository;
import com.greenacademy.doan.repository.ProductVariantRepository;
import com.greenacademy.doan.repository.ServiceRepository;
import com.greenacademy.doan.service.ComboService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class ComboServiceImpl implements ComboService {

    private final ComboRepository comboRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ServiceRepository serviceRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<ComboResponse> getAllCombos(Pageable pageable) {
        try {
            return comboRepository.findAll(pageable).map(ComboResponse::fromEntity);
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Lỗi khi lấy danh sách combo: " + ex.getMessage(), ex);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ComboResponse getComboById(Integer id) {
        try {
            Combo combo = comboRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Combo không tồn tại với id: " + id));
            return ComboResponse.fromEntity(combo);
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Lỗi khi lấy chi tiết combo: " + ex.getMessage(), ex);
        }
    }

    @Override
    @Transactional
    public ComboResponse createCombo(ComboRequest request) {
        try {
            Combo combo = new Combo();
            combo.setName(request.getName());
            combo.setDescription(request.getDescription());
            combo.setImageUrl(request.getImageUrl());
            combo.setPrice(request.getPrice());
            combo.setIsActive(request.getIsActive() != null && request.getIsActive());

            Set<ComboItem> items = request.getItems().stream().map(itemRequest -> {
                ComboItem item = new ComboItem();
                if (itemRequest.getProductId() != null) {
                    Product product = productRepository.findById(itemRequest.getProductId())
                            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm: " + itemRequest.getProductId()));
                    item.setProduct(product);
                    
                    // Nếu có variantId, lưu thông tin biến thể
                    if (itemRequest.getVariantId() != null) {
                        ProductVariant variant = productVariantRepository.findById(itemRequest.getVariantId())
                                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy biến thể sản phẩm: " + itemRequest.getVariantId()));
                        item.setProductVariant(variant);
                    }
                } else if (itemRequest.getServiceId() != null) {
                    com.greenacademy.doan.domain.Service serviceEntity = serviceRepository.findById(itemRequest.getServiceId())
                            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy dịch vụ: " + itemRequest.getServiceId()));
                    item.setService(serviceEntity);
                } else {
                    throw new IllegalArgumentException("Combo item bắt buộc phải có productId hoặc serviceId.");
                }
                item.setQuantity(itemRequest.getQuantity());
                item.setCombo(combo);
                return item;
            }).collect(Collectors.toSet());

            combo.setItems(items);

            Combo savedCombo = comboRepository.save(combo);
            return ComboResponse.fromEntity(savedCombo);
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Lỗi khi tạo combo: " + ex.getMessage(), ex);
        }
    }

    @Override
    @Transactional
    public ComboResponse updateCombo(Integer id, ComboRequest request) {
        try {
            Combo combo = comboRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy combo với id: " + id));

            combo.setName(request.getName());
            combo.setDescription(request.getDescription());
            combo.setImageUrl(request.getImageUrl());
            combo.setPrice(request.getPrice());
            if (request.getIsActive() != null) {
                combo.setIsActive(request.getIsActive());
            }

            combo.getItems().clear();

            Set<ComboItem> newItems = request.getItems().stream().map(itemRequest -> {
                ComboItem item = new ComboItem();
                if (itemRequest.getProductId() != null) {
                    Product product = productRepository.findById(itemRequest.getProductId()).orElseThrow(() -> new ResourceNotFoundException("Sản phẩm không tồn tại"));
                    item.setProduct(product);
                    
                    // Nếu có variantId, lưu thông tin biến thể
                    if (itemRequest.getVariantId() != null) {
                        ProductVariant variant = productVariantRepository.findById(itemRequest.getVariantId())
                                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy biến thể sản phẩm: " + itemRequest.getVariantId()));
                        item.setProductVariant(variant);
                    }
                } else {
                    com.greenacademy.doan.domain.Service serviceEntity = serviceRepository.findById(itemRequest.getServiceId()).orElseThrow(() -> new ResourceNotFoundException("Dịch vụ không tồn tại"));
                    item.setService(serviceEntity);
                }
                item.setQuantity(itemRequest.getQuantity());
                item.setCombo(combo);
                return item;
            }).collect(Collectors.toSet());

            combo.getItems().addAll(newItems);

            Combo updatedCombo = comboRepository.save(combo);
            return ComboResponse.fromEntity(updatedCombo);
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Lỗi khi cập nhật combo: " + ex.getMessage(), ex);
        }
    }

    @Override
    @Transactional
    public void deleteCombo(Integer id) {
        try {
            if (!comboRepository.existsById(id)) {
                throw new ResourceNotFoundException("Không tìm thấy combo với id: " + id);
            }
            comboRepository.deleteById(id);
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Lỗi khi xóa combo: " + ex.getMessage(), ex);
        }
    }
}