package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Lớp này là cầu nối giữa hệ thống quản lý người dùng của bạn (bảng 'profiles')
 * và cơ chế xác thực của Spring Security.
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final ProfileRepository profileRepository;

    /**
     * Spring Security sẽ tự động gọi phương thức này khi một người dùng cố gắng đăng nhập.
     * Nhiệm vụ của nó là tìm người dùng trong database dựa trên username.
     *
     * @param username Tên đăng nhập mà người dùng cung cấp.
     * @return một đối tượng UserDetails chứa thông tin người dùng (nếu tìm thấy).
     * @throws UsernameNotFoundException nếu không tìm thấy người dùng.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // SỬA LỖI: Thêm phương thức .orElseThrow() vào cuối chuỗi lệnh.
        return profileRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
    }
}