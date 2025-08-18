package com.greenacademy.doan.model.response;

import com.greenacademy.doan.domain.Banner;
import lombok.Data;
import java.time.Instant;
import java.time.LocalDate;

@Data
public class BannerResponse {
    private Integer id;
    private String title;
    private String imageUrl;
    private String linkUrl;
    // Enum chữ thường: home_top, home_middle, sidebar, footer
    private Banner.Position position;
    private Boolean isActive;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer priority;
    private Instant createdAt;
    private Instant updatedAt;
}
