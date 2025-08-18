package com.greenacademy.doan.model.request;

import com.greenacademy.doan.domain.Banner;
import lombok.Data;
import java.time.LocalDate;

@Data
public class BannerRequest {
    private String title;
    private String imageUrl;
    private String linkUrl;
    // Giá trị phải là chữ thường: home_top, home_middle, sidebar, footer
    private String position;
    private Boolean isActive;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer priority;
}
