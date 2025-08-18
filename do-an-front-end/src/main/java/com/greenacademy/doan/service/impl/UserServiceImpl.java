package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.domain.*;
import com.greenacademy.doan.exception.ResourceNotFoundException;
import com.greenacademy.doan.model.request.UserCreationRequest;
import com.greenacademy.doan.model.request.UserUpdateRequest;
import com.greenacademy.doan.model.response.UserResponse;
import com.greenacademy.doan.repository.*;
import com.greenacademy.doan.service.UserService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service implementation cho UserService
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final ProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;
    private final CustomerRepository customerRepository;
    private final CustomerTierRepository customerTierRepository;
    private final StaffRepository staffRepository;
    private final AdminRepository adminRepository;

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Lấy danh sách tất cả người dùng (đã phân trang).
     */
    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return profileRepository.findAll(pageable)
                .map(UserResponse::fromEntity);
    }

    /**
     * Lấy danh sách người dùng theo role (đã phân trang).
     */
    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getUsersByRole(String role, Pageable pageable) {
        try {
            Profile.Role roleEnum = Profile.Role.valueOf(role);
            return profileRepository.findByRole(roleEnum, pageable)
                    .map(UserResponse::fromEntity);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role provided: " + role);
        }
    }

    /**
     * Thay đổi vai trò của một người dùng.
     */
    @Override
    @Transactional
    public UserResponse changeUserRole(Integer userId, String newRole) {
        // 1. Tìm profile của người dùng trong database
        Profile profile = profileRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        try {
            // 2. Chuyển đổi chuỗi newRole thành Enum để đảm bảo tính hợp lệ
            Profile.Role roleEnum = Profile.Role.valueOf(newRole);
            profile.setRole(roleEnum);

            // --- BỔ SUNG LOGIC ---
            if (roleEnum == Profile.Role.user) {
                // Nếu chuyển sang user, tạo customer nếu chưa có
                boolean hasCustomer = customerRepository.findByProfile_Id(profile.getId()).isPresent();
                if (!hasCustomer) {
                    Customer customer = new Customer();
                    customer.setProfile(profile);
                    customerTierRepository.findById(1).ifPresent(customer::setTier);
                    customerRepository.save(customer);
                }
                // Nếu có staff thì xóa staff
                staffRepository.findByProfile_Id(profile.getId()).ifPresent(staffRepository::delete);
            } else if (roleEnum == Profile.Role.staff) {
                // Nếu chuyển sang staff, tạo staff nếu chưa có
                boolean hasStaff = staffRepository.findByProfile_Id(profile.getId()).isPresent();
                if (!hasStaff) {
                    Staff staff = new Staff();
                    staff.setProfile(profile);
                    staffRepository.save(staff);
                }
                // Nếu có customer thì xóa customer
                customerRepository.findByProfile_Id(profile.getId()).ifPresent(customerRepository::delete);
            } else {
                // Nếu chuyển sang role khác, xóa cả customer và staff nếu có
                customerRepository.findByProfile_Id(profile.getId()).ifPresent(customerRepository::delete);
                staffRepository.findByProfile_Id(profile.getId()).ifPresent(staffRepository::delete);
            }
            // --- END LOGIC ---

            // 3. Lưu lại profile đã được cập nhật
            Profile updatedProfile = profileRepository.save(profile);

            // 4. Trả về DTO cho controller
            return UserResponse.fromEntity(updatedProfile);

        } catch (IllegalArgumentException e) {
            // Ném ra lỗi nếu chuỗi role không hợp lệ (vd: "admn")
            throw new IllegalArgumentException("Invalid role provided: " + newRole);
        }
    }

    @Override
    @Transactional
    public UserResponse updateUser(Integer userId, UserUpdateRequest request) {
        System.out.println("[UPDATE USER] Request data: " + request);
        Profile profile = profileRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        try {
            System.out.println("[UPDATE USER] Before update: " + profile);

            if (request.getUsername() != null && !request.getUsername().equals(profile.getUsername())) {
                System.out.println("[UPDATE USER] Change username: " + profile.getUsername() + " -> " + request.getUsername());
                profile.setUsername(request.getUsername());
            }
            if (request.getFullName() != null && !request.getFullName().equals(profile.getFullName())) {
                System.out.println("[UPDATE USER] Change fullName: " + profile.getFullName() + " -> " + request.getFullName());
                profile.setFullName(request.getFullName());
            }
            if (request.getEmail() != null && !request.getEmail().equals(profile.getEmail())) {
                System.out.println("[UPDATE USER] Change email: " + profile.getEmail() + " -> " + request.getEmail());
                profile.setEmail(request.getEmail());
            }
            if (request.getPhone() != null && !request.getPhone().equals(profile.getPhone())) {
                System.out.println("[UPDATE USER] Change phone: " + profile.getPhone() + " -> " + request.getPhone());
                profile.setPhone(request.getPhone());
            }
            
            // Xử lý thay đổi role trước khi save profile
            if (request.getRole() != null && !request.getRole().equalsIgnoreCase(profile.getRole().name())) {
                System.out.println("[UPDATE USER] Change role: " + profile.getRole() + " -> " + request.getRole());
                Profile.Role newRole = Profile.Role.valueOf(request.getRole().toLowerCase());
                
                // Xử lý entity liên quan trước khi đổi role
                if (newRole == Profile.Role.staff) {
                    // Xóa customer và admin trước bằng native query
                    try {
                        // Xóa customer trực tiếp
                        entityManager.createNativeQuery("DELETE FROM customers WHERE profile_id = ?")
                                .setParameter(1, profile.getId())
                                .executeUpdate();
                        
                        // Xóa admin trực tiếp
                        entityManager.createNativeQuery("DELETE FROM admins WHERE profile_id = ?")
                                .setParameter(1, profile.getId())
                                .executeUpdate();
                        
                        entityManager.flush();
                        entityManager.clear();
                    } catch (Exception ex) {
                        System.err.println("[UPDATE USER] Error when deleting customer/admin entities: " + ex.getMessage());
                        ex.printStackTrace();
                        throw ex;
                    }
                    
                    // Tạo staff nếu chưa có
                    boolean hasStaff = staffRepository.findByProfile_Id(profile.getId()).isPresent();
                    if (!hasStaff) {
                        Staff staff = new Staff();
                        staff.setProfile(profile);
                        staffRepository.save(staff);
                        entityManager.flush();
                        entityManager.clear();
                    }
                    
                } else if (newRole == Profile.Role.user) {
                    // Xóa staff và admin trước bằng native query
                    try {
                        // Xóa staff trực tiếp
                        entityManager.createNativeQuery("DELETE FROM staff WHERE profile_id = ?")
                                .setParameter(1, profile.getId())
                                .executeUpdate();
                        
                        // Xóa admin trực tiếp
                        entityManager.createNativeQuery("DELETE FROM admins WHERE profile_id = ?")
                                .setParameter(1, profile.getId())
                                .executeUpdate();
                        
                        entityManager.flush();
                        entityManager.clear();
                    } catch (Exception ex) {
                        System.err.println("[UPDATE USER] Error when deleting staff/admin entities: " + ex.getMessage());
                        ex.printStackTrace();
                        throw ex;
                    }
                    
                    // Tạo customer nếu chưa có
                    boolean hasCustomer = customerRepository.findByProfile_Id(profile.getId()).isPresent();
                    if (!hasCustomer) {
                        Customer customer = new Customer();
                        customer.setProfile(profile);
                        customerTierRepository.findById(1).ifPresent(customer::setTier);
                        customerRepository.save(customer);
                        entityManager.flush();
                        entityManager.clear();
                    }
                    
                } else if (newRole == Profile.Role.admin) {
                    // Xóa staff và customer trước bằng native query
                    try {
                        // Xóa staff trực tiếp
                        entityManager.createNativeQuery("DELETE FROM staff WHERE profile_id = ?")
                                .setParameter(1, profile.getId())
                                .executeUpdate();
                        
                        // Xóa customer trực tiếp
                        entityManager.createNativeQuery("DELETE FROM customers WHERE profile_id = ?")
                                .setParameter(1, profile.getId())
                                .executeUpdate();
                        
                        entityManager.flush();
                        entityManager.clear();
                    } catch (Exception ex) {
                        System.err.println("[UPDATE USER] Error when deleting staff/customer entities: " + ex.getMessage());
                        ex.printStackTrace();
                        throw ex;
                    }
                    
                    // Tạo admin nếu chưa có
                    boolean hasAdmin = adminRepository.findByProfile_Id(profile.getId()).isPresent();
                    if (!hasAdmin) {
                        Admin admin = new Admin();
                        admin.setProfile(profile);
                        adminRepository.save(admin);
                        entityManager.flush();
                        entityManager.clear();
                    }
                }
                
                // Đổi role sau khi xử lý xong entity liên quan
                profile.setRole(newRole);
            }

            // Save profile sau khi đã xử lý tất cả entity liên quan
            Profile updatedProfile = profileRepository.save(profile);
            System.out.println("[UPDATE USER] After update: " + updatedProfile);
            return UserResponse.fromEntity(updatedProfile);
            
        } catch (Exception e) {
            System.err.println("[UPDATE USER] Error: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    @Transactional
    public UserResponse createUser(UserCreationRequest request) {
        Profile profile = new Profile();
        profile.setUsername(request.getUsername());
        profile.setFullName(request.getFullName());
        profile.setEmail(request.getEmail());
        profile.setPhone(request.getPhone());
        profile.setAddress(request.getAddress());
        profile.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        // Nếu request có role staff thì set staff, mặc định là user
        if (request.getRole() != null && request.getRole().equalsIgnoreCase("staff")) {
            profile.setRole(Profile.Role.staff);
        } else {
            profile.setRole(Profile.Role.user);
        }

        Profile savedProfile = profileRepository.save(profile);
        // Nếu là staff thì tạo staff entity
        if (savedProfile.getRole() == Profile.Role.staff) {
            Staff staff = new Staff();
            staff.setProfile(savedProfile);
            staffRepository.save(staff);
        } else {
            // Nếu là user thì tạo customer entity
            Customer customer = new Customer();
            customer.setProfile(savedProfile);
            customerTierRepository.findById(1).ifPresent(customer::setTier);
            customerRepository.save(customer); // Không cần gán lại biến customer
        }
        return UserResponse.fromEntity(savedProfile);
    }

    /**
     * Tìm kiếm người dùng theo keyword (username, email, fullName, phone).
     */
    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> searchUsers(String keyword, Pageable pageable) {
        return profileRepository
            .findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrFullNameContainingIgnoreCaseOrPhoneContainingIgnoreCase(
                keyword, keyword, keyword, keyword, pageable)
            .map(UserResponse::fromEntity);
    }
}