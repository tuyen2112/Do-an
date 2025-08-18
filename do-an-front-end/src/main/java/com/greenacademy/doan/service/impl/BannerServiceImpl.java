package com.greenacademy.doan.service.impl;
import org.springframework.transaction.annotation.Transactional;

import com.greenacademy.doan.domain.Banner;
import com.greenacademy.doan.model.request.BannerRequest;
import com.greenacademy.doan.model.response.BannerResponse;
import com.greenacademy.doan.repository.BannerRepository;
import com.greenacademy.doan.service.BannerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BannerServiceImpl implements BannerService {
    private final BannerRepository bannerRepository;

    @Override
    public Page<Banner> getAllBanners(Pageable pageable) {
        return bannerRepository.findAll(pageable);
    }

    @Override
    public Banner getBannerById(Integer id) {
        return bannerRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public Banner createBanner(Banner banner) {
        return bannerRepository.save(banner);
    }

    @Override
    @Transactional
    public Banner updateBanner(Integer id, Banner banner) {
        Banner old = bannerRepository.findById(id).orElse(null);
        if (old == null) return null;
        
        banner.setId(id);
        // Giữ lại createdAt từ banner cũ
        banner.setCreatedAt(old.getCreatedAt());
        // Luôn cập nhật updatedAt là thời điểm hiện tại khi sửa
        banner.setUpdatedAt(java.time.Instant.now());
        
        // Giữ lại các giá trị ngày nếu là null
        if (banner.getStartDate() == null) banner.setStartDate(old.getStartDate());
        if (banner.getEndDate() == null) banner.setEndDate(old.getEndDate());
        if (banner.getIsActive() == null) banner.setIsActive(old.getIsActive());
        if (banner.getPriority() == null) banner.setPriority(old.getPriority());
        
        return bannerRepository.save(banner);
    }

    @Override
    @Transactional
    public void deleteBanner(Integer id) {
        bannerRepository.deleteById(id);
    }
    // DTO mapping logic
    @Override
    public Page<BannerResponse> getAllBannerResponses(Pageable pageable) {
        return getAllBanners(pageable).map(this::toResponse);
    }

    @Override
    public BannerResponse getBannerResponseById(Integer id) {
        Banner banner = getBannerById(id);
        if (banner == null) return null;
        return toResponse(banner);
    }

    @Override
    @Transactional
    public BannerResponse createBanner(BannerRequest request) {
        Banner banner = toEntity(request);
        Banner saved = createBanner(banner);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public BannerResponse updateBanner(Integer id, BannerRequest request) {
        try {
            System.out.println("Updating banner with ID: " + id); // Log cho debug
            System.out.println("Request data: " + request); // Log request data
            
            Banner banner = toEntity(request);
            banner.setId(id);
            
            Banner updated = updateBanner(id, banner);
            if (updated == null) {
                System.out.println("Banner not found with ID: " + id);
                return null;
            }
            
            System.out.println("Updated banner: " + updated); // Log kết quả
            return toResponse(updated);
        } catch (Exception e) {
            System.err.println("Error updating banner: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public Banner toEntity(BannerRequest req) {
        try {
            Banner banner = new Banner();
            
            // Set các trường cơ bản
            banner.setTitle(req.getTitle());
            banner.setImageUrl(req.getImageUrl());
            banner.setLinkUrl(req.getLinkUrl() != null ? req.getLinkUrl() : "");
            
            // Xử lý position
            if (req.getPosition() != null) {
                String pos = req.getPosition().trim().replaceAll("[ -]", "_").toLowerCase();
                try {
                    banner.setPosition(Banner.Position.valueOf(pos));
                } catch (IllegalArgumentException e) {
                    banner.setPosition(Banner.Position.home_top);
                }
            } else {
                banner.setPosition(Banner.Position.home_top);
            }
            
            // Set các trường boolean/number với giá trị mặc định
            banner.setIsActive(req.getIsActive());
            banner.setPriority(req.getPriority());
            
            // Set các trường ngày
            banner.setStartDate(req.getStartDate());
            banner.setEndDate(req.getEndDate());
            
            // Set thời gian tạo/cập nhật cho banner mới
            if (banner.getId() == null) {
                banner.setCreatedAt(java.time.Instant.now());
                banner.setUpdatedAt(java.time.Instant.now());
            }
            
            return banner;
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi chuyển đổi dữ liệu banner: " + e.getMessage());
        }
    }

    public BannerResponse toResponse(Banner banner) {
        BannerResponse resp = new BannerResponse();
        resp.setId(banner.getId());
        resp.setTitle(banner.getTitle());
        resp.setImageUrl(banner.getImageUrl());
        resp.setLinkUrl(banner.getLinkUrl());
        resp.setPosition(banner.getPosition());
        resp.setIsActive(banner.getIsActive());
        resp.setStartDate(banner.getStartDate());
        resp.setEndDate(banner.getEndDate());
        resp.setPriority(banner.getPriority());
        resp.setCreatedAt(banner.getCreatedAt());
        resp.setUpdatedAt(banner.getUpdatedAt());
        return resp;
    }
}
