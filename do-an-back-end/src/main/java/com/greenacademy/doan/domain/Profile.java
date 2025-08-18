package com.greenacademy.doan.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "profiles")
public class Profile implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "profile_id", nullable = false)
    private Integer id;

    @Size(max = 50)
    @NotNull
    @Column(name = "username", nullable = false, length = 50)
    private String username;

    @Size(max = 255)
    @NotNull
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Size(max = 100)
    @NotNull
    @Column(name = "email", nullable = false, length = 100)
    private String email;

    @Size(max = 100)
    @NotNull
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Size(max = 20)
    @NotNull
    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    @Lob
    @Column(name = "address")
    private String address;

    @Size(max = 255)
    @Column(name = "reset_token")
    private String resetToken;

    @Column(name = "reset_token_expiry")
    private Instant resetTokenExpiry;

    public enum Role {
        admin,
        staff,
        user
    }

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "created_at")
    private Instant createdAt;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    @OneToOne(mappedBy = "profile")
    @JsonIgnore
    private Admin admin;

    @OneToMany(mappedBy = "profile")
    private Set<AuditLog> auditLogs = new LinkedHashSet<>();

    @OneToOne(mappedBy = "profile")
    @JsonIgnore
    private Customer customer;

    @OneToOne(mappedBy = "profile")
    @JsonIgnore
    private Staff staff;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Phương thức này cung cấp vai trò (quyền) của người dùng cho Spring Security.
        return List.of(new SimpleGrantedAuthority(this.role.name()));
    }

    @Override
    public String getPassword() {
        // Lombok đã tự tạo getter này cho trường 'password'.
        return this.passwordHash;
    }

    @Override
    public String getUsername() {
        // Lombok đã tự tạo getter này cho trường 'username'.
        return this.username;
    }

    // Với mục đích của dự án, ta mặc định các tài khoản luôn hợp lệ.
    @Override
    public boolean isAccountNonExpired() {
        return true; // Tài khoản không bao giờ hết hạn
    }
    @Override
    public boolean isAccountNonLocked() {
        return true; // Tài khoản không bị khóa
    }
    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Mật khẩu không bao giờ hết hạn
    }
    @Override
    public boolean isEnabled() {
        return true; // Tài khoản luôn được kích hoạt
    }
}