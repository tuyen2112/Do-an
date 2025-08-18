package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.domain.Profile;
import com.greenacademy.doan.domain.Staff;
import com.greenacademy.doan.exception.ResourceNotFoundException;
import com.greenacademy.doan.model.request.StaffRequest;
import com.greenacademy.doan.model.response.StaffResponse;
import com.greenacademy.doan.repository.ProfileRepository;
import com.greenacademy.doan.repository.StaffRepository;
import com.greenacademy.doan.service.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class StaffServiceImpl implements StaffService {

    private final StaffRepository staffRepository;
    private final ProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public Page<StaffResponse> getAllStaff(Pageable pageable) {
        return staffRepository.findAll(pageable).map(StaffResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public StaffResponse getStaffById(Integer id) {
        return staffRepository.findById(id)
                .map(StaffResponse::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + id));
    }

    @Override
    @Transactional
    public StaffResponse createStaff(StaffRequest request) {
        // Check if email already exists
        if (profileRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists.");
        }

        // 1. Create the Profile entity
        Profile profile = new Profile();
        profile.setUsername(request.getEmail()); // Use email as username
        profile.setEmail(request.getEmail());
        profile.setFullName(request.getFullName());
        profile.setPhone(request.getPhone());
        profile.setAddress(request.getAddress());
        profile.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        profile.setRole(Profile.Role.staff);
        Profile savedProfile = profileRepository.save(profile);

        // 2. Create the Staff entity
        Staff staff = new Staff();
        staff.setProfile(savedProfile);

        Staff savedStaff = staffRepository.save(staff);
        return StaffResponse.fromEntity(savedStaff);
    }

    @Override
    @Transactional
    public StaffResponse updateStaff(Integer id, StaffRequest request) {
        // 1. Find the existing staff member
        Staff staff = staffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + id));

        Profile profile = staff.getProfile();

        // 2. Update profile information
        profile.setFullName(request.getFullName());
        profile.setPhone(request.getPhone());
        if (StringUtils.hasText(request.getAddress())) {
            profile.setAddress(request.getAddress());
        }
        // Note: For an update, we typically don't change the email/username or password here.
        // Password changes should have a separate, more secure flow.

        // 3. Save the staff entity (changes to profile will be cascaded)
        Staff updatedStaff = staffRepository.save(staff);
        return StaffResponse.fromEntity(updatedStaff);
    }

    @Override
    @Transactional
    public void deleteStaff(Integer id) {
        // Find the staff record to ensure it exists before trying to delete
        Staff staff = staffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + id));

        // Delete the associated profile.
        // The staff record will be deleted automatically by the database's
        // "ON DELETE CASCADE" constraint. This is a clean and reliable way to delete.
        profileRepository.delete(staff.getProfile());
    }
}