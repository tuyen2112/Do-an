    public static class Mapper {
        public static BannerResponse toResponse(Banner banner) {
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

        public static Banner toEntity(BannerRequest req) {
            Banner banner = new Banner();
            banner.setTitle(req.getTitle());
            banner.setImageUrl(req.getImageUrl());
            banner.setLinkUrl(req.getLinkUrl());
            banner.setPosition(req.getPosition());
            banner.setIsActive(req.getIsActive());
            banner.setStartDate(req.getStartDate());
            banner.setEndDate(req.getEndDate());
            banner.setPriority(req.getPriority());
            return banner;
        }
    }
package com.greenacademy.doan.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;
import java.time.LocalDate;
import com.greenacademy.doan.domain.BannerPosition;

@Getter
@Setter
@Entity
@Table(name = "banners")
public class Banner {
    public enum Position {
        home_top,
        home_middle,
        sidebar,
        footer
    }
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "banner_id", nullable = false)
    private Integer id;

    @Size(max = 255)
    @Column(name = "title")
    private String title;

    @NotNull
    @Lob
    @Column(name = "image_url", nullable = false)
    private String imageUrl;

    @Lob
    @Column(name = "link_url")
    private String linkUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "position")
    private Position position = Position.home_top;

    @ColumnDefault("1")
    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @ColumnDefault("0")
    @Column(name = "priority")
    private Integer priority;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "created_at")
    private Instant createdAt;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "updated_at")
    private Instant updatedAt;
}
