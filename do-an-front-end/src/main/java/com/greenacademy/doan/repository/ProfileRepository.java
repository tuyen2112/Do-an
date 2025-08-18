package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProfileRepository extends JpaRepository<Profile, Integer> {
    /**
     * Search profiles by keyword (matches username, email, fullName, or phone).
     */
    Page<Profile> findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrFullNameContainingIgnoreCaseOrPhoneContainingIgnoreCase(
        String username,
        String email,
        String fullName,
        String phone,
        Pageable pageable
    );

    Optional<Profile> findByUsername(String username);

    /**
     * --- THÊM PHƯƠNG THỨC NÀY ---
     * Tự động tạo câu lệnh kiểm tra sự tồn tại của một username.
     * Trả về true nếu username đã có, ngược lại trả về false.
     */
    boolean existsByUsername(String username);

    /**
     * --- THÊM PHƯƠNG THỨC NÀY ---
     * Tự động tạo câu lệnh kiểm tra sự tồn tại của một email.
     */
    boolean existsByEmail(String email);

    /**
     * Tìm tất cả profile theo role
     */
    List<Profile> findByRole(Profile.Role role);

    /**
     * Tìm tất cả profile theo role với phân trang
     */
    Page<Profile> findByRole(Profile.Role role, Pageable pageable);

    Optional<Profile> findByEmail(String email);

    Optional<Profile> findByPhone(String phone);

    Optional<Profile> findByResetToken(String resetToken);
}