package com.greenacademy.doan.api;

import com.greenacademy.doan.domain.Banner;
import com.greenacademy.doan.model.request.BannerRequest;
import com.greenacademy.doan.model.response.BannerResponse;
import com.greenacademy.doan.service.BannerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/banners")
@RequiredArgsConstructor
public class BannerController {
    private final BannerService bannerService;

    // Lấy danh sách vị trí banner (enum)
    @GetMapping("/positions")
    public ResponseEntity<Banner.Position[]> getBannerPositions() {
        return ResponseEntity.ok(Banner.Position.values());
    }

    // Lấy tất cả banner dạng phân trang, trả về DTO
    @GetMapping
    public ResponseEntity<Page<BannerResponse>> getAllBanners(Pageable pageable) {
        return ResponseEntity.ok(bannerService.getAllBannerResponses(pageable));
    }

    // Lấy chi tiết banner theo id, trả về DTO
    @GetMapping("/{id}")
    public ResponseEntity<BannerResponse> getBannerById(@PathVariable Integer id) {
        BannerResponse resp = bannerService.getBannerResponseById(id);
        if (resp == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Banner not found");
        }
        return ResponseEntity.ok(resp);
    }

    // Tạo mới banner từ DTO request
    @PostMapping
    public ResponseEntity<BannerResponse> createBanner(@RequestBody BannerRequest request) {
        return ResponseEntity.ok(bannerService.createBanner(request));
    }

    // Cập nhật banner từ DTO request
    @PutMapping("/{id}")
    public ResponseEntity<BannerResponse> updateBanner(@PathVariable Integer id, @RequestBody BannerRequest request) {
        return ResponseEntity.ok(bannerService.updateBanner(id, request));
    }

    // Xóa banner theo id
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBanner(@PathVariable Integer id) {
        bannerService.deleteBanner(id);
    }


}
