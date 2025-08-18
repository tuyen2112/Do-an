package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.domain.Customer;
import com.greenacademy.doan.domain.Loyalty;
import com.greenacademy.doan.domain.Profile;
import com.greenacademy.doan.exception.ResourceNotFoundException;
import com.greenacademy.doan.model.request.LoginRequest;
import com.greenacademy.doan.model.request.UserCreationRequest;
import com.greenacademy.doan.model.response.JwtAuthenticationResponse;
import com.greenacademy.doan.model.response.UserResponse;
import com.greenacademy.doan.repository.CustomerRepository;
import com.greenacademy.doan.repository.CustomerTierRepository;
import com.greenacademy.doan.repository.LoyaltyRepository;
import com.greenacademy.doan.repository.ProfileRepository;
import com.greenacademy.doan.service.AuthService;
import com.greenacademy.doan.service.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final ProfileRepository profileRepository;
    private final CustomerRepository customerRepository;
    private final LoyaltyRepository loyaltyRepository;
    private final CustomerTierRepository tierRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Override
    @Transactional
    public Profile signup(UserCreationRequest request) {
        log.info("Bắt đầu đăng ký user với username: {}", request.getUsername());
        
        // Kiểm tra username đã tồn tại
        if (profileRepository.existsByUsername(request.getUsername())) {
            log.warn("Đăng ký thất bại: Username '{}' đã tồn tại", request.getUsername());
            throw new IllegalArgumentException("Username đã được sử dụng. Vui lòng chọn username khác.");
        }
        
        // Kiểm tra email đã tồn tại
        if (profileRepository.existsByEmail(request.getEmail())) {
            log.warn("Đăng ký thất bại: Email '{}' đã được đăng ký", request.getEmail());
            throw new IllegalArgumentException("Email đã được đăng ký. Vui lòng sử dụng email khác.");
        }

        try {
            // Tạo Profile mới
            Profile profile = new Profile();
            profile.setUsername(request.getUsername());
            profile.setEmail(request.getEmail());
            profile.setFullName(request.getFullName());
            profile.setPhone(request.getPhone());
            profile.setAddress(request.getAddress());
            profile.setRole(Profile.Role.user);
            profile.setPasswordHash(passwordEncoder.encode(request.getPassword()));
            profile.setCreatedAt(Instant.now());
            profile.setUpdatedAt(Instant.now());

            Profile savedProfile = profileRepository.save(profile);
            log.info("Đã tạo Profile thành công với ID: {}", savedProfile.getId());

            // Tạo Customer
            Customer customer = new Customer();
            customer.setProfile(savedProfile);
            customer.setCreatedAt(Instant.now());
            customer.setUpdatedAt(Instant.now());

            // Gán tier mặc định (Bronze)
            tierRepository.findById(1).ifPresentOrElse(
                customer::setTier,
                () -> log.warn("Không tìm thấy tier mặc định với ID 1")
            );

            Customer savedCustomer = customerRepository.save(customer);
            log.info("Đã tạo Customer thành công với ID: {}", savedCustomer.getId());

            // Tạo Loyalty
            Loyalty loyalty = new Loyalty();
            loyalty.setCustomer(savedCustomer);
            loyalty.setPoints(0);
            
            loyaltyRepository.save(loyalty);
            log.info("Đã tạo Loyalty thành công cho customer ID: {}", savedCustomer.getId());

            log.info("Đăng ký thành công cho user: {}", request.getUsername());
            return savedProfile;
            
        } catch (Exception e) {
            log.error("Lỗi khi đăng ký user: {}", e.getMessage(), e);
            throw new RuntimeException("Có lỗi xảy ra trong quá trình đăng ký. Vui lòng thử lại sau.");
        }
    }

    @Override
    public JwtAuthenticationResponse login(LoginRequest request) {
        log.info("Bắt đầu đăng nhập cho username: {}", request.getUsername());
        
        try {
            // Xác thực thông tin đăng nhập
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

            // Lấy thông tin user
            Profile userProfile = profileRepository.findByUsername(request.getUsername())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user với username: " + request.getUsername()));

            // Kiểm tra trạng thái tài khoản
            if (!userProfile.isEnabled()) {
                log.warn("Đăng nhập thất bại: Tài khoản bị vô hiệu hóa cho user: {}", request.getUsername());
                throw new IllegalArgumentException("Tài khoản đã bị vô hiệu hóa. Vui lòng liên hệ admin.");
            }

            // Tạo claims cho JWT
            Map<String, Object> extraClaims = new HashMap<>();
            extraClaims.put("role", userProfile.getRole().name());
            extraClaims.put("userId", userProfile.getId());
            extraClaims.put("email", userProfile.getEmail());

            // Sinh token
            String accessToken = jwtService.generateToken(extraClaims, userProfile);
            String refreshToken = jwtService.generateRefreshToken(new HashMap<>(), userProfile);

            // Cập nhật thời gian cập nhật
            userProfile.setUpdatedAt(Instant.now());
            profileRepository.save(userProfile);

            // Tạo response
            JwtAuthenticationResponse response = new JwtAuthenticationResponse();
            response.setToken(accessToken);
            response.setRefreshToken(refreshToken);
            response.setTokenExpiresAt(Instant.now().plusSeconds(30 * 60)); // 30 phút
            response.setRefreshTokenExpiresAt(Instant.now().plusSeconds(7 * 24 * 60 * 60)); // 7 ngày
            
            // Thêm thông tin user
            UserResponse userResponse = UserResponse.builder()
                    .profileId(userProfile.getId())
                    .username(userProfile.getUsername())
                    .email(userProfile.getEmail())
                    .fullName(userProfile.getFullName())
                    .phone(userProfile.getPhone())
                    .role(userProfile.getRole().name())
                    .passwordHash(userProfile.getPasswordHash())
                    .address(userProfile.getAddress())
                    .createdAt(userProfile.getCreatedAt())
                    .updatedAt(userProfile.getUpdatedAt())
                    .build();

            response.setUser(userResponse);

            log.info("Đăng nhập thành công cho user: {} (ID: {})", request.getUsername(), userProfile.getId());
            return response;

        } catch (BadCredentialsException e) {
            log.warn("Đăng nhập thất bại: Thông tin đăng nhập không chính xác cho user: {}", request.getUsername());
            throw new IllegalArgumentException("Tên đăng nhập hoặc mật khẩu không chính xác.");
        } catch (AuthenticationException e) {
            log.error("Lỗi xác thực khi đăng nhập: {}", e.getMessage(), e);
            throw new RuntimeException("Có lỗi xảy ra trong quá trình xác thực. Vui lòng thử lại sau.");
        } catch (Exception e) {
            log.error("Lỗi không xác định khi đăng nhập: {}", e.getMessage(), e);
            throw new RuntimeException("Có lỗi xảy ra trong quá trình đăng nhập. Vui lòng thử lại sau.");
        }
    }

    @Override
    public JwtAuthenticationResponse refreshToken(String refreshToken) {
        log.info("Bắt đầu làm mới token");
        
        try {
            // Extract username từ refresh token
            String username = jwtService.extractUsername(refreshToken);
            if (username == null) {
                log.warn("Làm mới token thất bại: Không thể extract username từ refresh token");
                throw new IllegalArgumentException("Refresh token không hợp lệ.");
            }

            // Lấy thông tin user
            Profile userProfile = profileRepository.findByUsername(username)
                    .orElseThrow(() -> {
                        log.warn("Làm mới token thất bại: Không tìm thấy user với username: {}", username);
                        return new ResourceNotFoundException("Không tìm thấy user.");
                    });

            // Kiểm tra tính hợp lệ của refresh token
            if (!jwtService.isTokenValid(refreshToken, userProfile)) {
                log.warn("Làm mới token thất bại: Refresh token không hợp lệ cho user: {}", username);
                throw new IllegalArgumentException("Refresh token đã hết hạn hoặc không hợp lệ.");
            }

            // Tạo claims cho access token mới
            Map<String, Object> extraClaims = new HashMap<>();
            extraClaims.put("role", userProfile.getRole().name());
            extraClaims.put("userId", userProfile.getId());
            extraClaims.put("email", userProfile.getEmail());

            // Sinh access token mới
            String newAccessToken = jwtService.generateToken(extraClaims, userProfile);

            // Tạo response
            JwtAuthenticationResponse response = new JwtAuthenticationResponse();
            response.setToken(newAccessToken);
            response.setRefreshToken(refreshToken); // Giữ lại refresh token cũ
            response.setTokenExpiresAt(Instant.now().plusSeconds(30 * 60)); // 30 phút
            response.setRefreshTokenExpiresAt(Instant.now().plusSeconds(7 * 24 * 60 * 60)); // 7 ngày
            
            // Thêm thông tin user
            UserResponse userResponse = UserResponse.builder()
                    .profileId(userProfile.getId())
                    .username(userProfile.getUsername())
                    .email(userProfile.getEmail())
                    .fullName(userProfile.getFullName())
                    .phone(userProfile.getPhone())
                    .role(userProfile.getRole().name())
                    .passwordHash(userProfile.getPasswordHash())
                    .address(userProfile.getAddress())
                    .createdAt(userProfile.getCreatedAt())
                    .updatedAt(userProfile.getUpdatedAt())
                    .build();

            response.setUser(userResponse);

            log.info("Làm mới token thành công cho user: {}", username);
            return response;

        } catch (IllegalArgumentException | ResourceNotFoundException e) {
            // Re-throw các lỗi đã xử lý
            throw e;
        } catch (Exception e) {
            log.error("Lỗi không xác định khi làm mới token: {}", e.getMessage(), e);
            throw new RuntimeException("Có lỗi xảy ra trong quá trình làm mới token. Vui lòng thử lại sau.");
        }
    }

    @Override
    public void logout(String username) {
        log.info("Bắt đầu logout cho user: {}", username);
        
        try {
            Profile userProfile = profileRepository.findByUsername(username)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user với username: " + username));

            // Cập nhật thời gian cập nhật
            userProfile.setUpdatedAt(Instant.now());
            profileRepository.save(userProfile);

            log.info("Logout thành công cho user: {}", username);
            
        } catch (Exception e) {
            log.error("Lỗi khi logout user {}: {}", username, e.getMessage(), e);
            // Không throw exception vì logout không nên làm crash ứng dụng
        }
    }

    @Override
    public boolean validateToken(String token) {
        try {
            String username = jwtService.extractUsername(token);
            if (username == null) {
                return false;
            }

            Profile userProfile = profileRepository.findByUsername(username)
                    .orElse(null);
            
            if (userProfile == null) {
                return false;
            }

            return jwtService.isTokenValid(token, userProfile);
            
        } catch (Exception e) {
            log.debug("Token validation failed: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public Profile getCurrentUser(String username) {
        return profileRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user với username: " + username));
    }

    @Override
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        log.info("Bắt đầu đổi mật khẩu cho user: {}", username);
        
        try {
            Profile userProfile = profileRepository.findByUsername(username)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user với username: " + username));

            // Kiểm tra mật khẩu cũ
            if (!passwordEncoder.matches(oldPassword, userProfile.getPasswordHash())) {
                log.warn("Đổi mật khẩu thất bại: Mật khẩu cũ không chính xác cho user: {}", username);
                throw new IllegalArgumentException("Mật khẩu cũ không chính xác.");
            }

            // Cập nhật mật khẩu mới
            userProfile.setPasswordHash(passwordEncoder.encode(newPassword));
            userProfile.setUpdatedAt(Instant.now());
            profileRepository.save(userProfile);

            log.info("Đổi mật khẩu thành công cho user: {}", username);
            return true;
            
        } catch (IllegalArgumentException | ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Lỗi khi đổi mật khẩu cho user {}: {}", username, e.getMessage(), e);
            throw new RuntimeException("Có lỗi xảy ra trong quá trình đổi mật khẩu. Vui lòng thử lại sau.");
        }
    }
}