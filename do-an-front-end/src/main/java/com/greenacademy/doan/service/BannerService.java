package com.greenacademy.doan.service;

import com.greenacademy.doan.domain.Banner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.greenacademy.doan.model.request.BannerRequest;
import com.greenacademy.doan.model.response.BannerResponse;

public interface BannerService {
    Page<Banner> getAllBanners(Pageable pageable);
    Banner getBannerById(Integer id);
    Banner createBanner(Banner banner);
    Banner updateBanner(Integer id, Banner banner);
    void deleteBanner(Integer id);

    // DTO methods for controller
    Page<BannerResponse> getAllBannerResponses(Pageable pageable);
    BannerResponse getBannerResponseById(Integer id);
    BannerResponse createBanner(BannerRequest request);
    BannerResponse updateBanner(Integer id, BannerRequest request);
    // Các hàm ánh xạ và xử lý DTO sẽ nằm ở BannerServiceImpl
}
