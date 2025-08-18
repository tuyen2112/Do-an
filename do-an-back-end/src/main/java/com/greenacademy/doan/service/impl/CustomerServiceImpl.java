package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.domain.Customer;
import com.greenacademy.doan.domain.CustomerTier;
import com.greenacademy.doan.domain.Profile;
import com.greenacademy.doan.exception.ResourceNotFoundException;
import com.greenacademy.doan.model.request.CustomerCreateRequest;
import com.greenacademy.doan.model.request.CustomerUpdateRequest;
import com.greenacademy.doan.model.response.CustomerResponse;
import com.greenacademy.doan.repository.CustomerRepository;
import com.greenacademy.doan.repository.CustomerTierRepository;
import com.greenacademy.doan.repository.ProfileRepository;
import com.greenacademy.doan.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final ProfileRepository profileRepository;
    private final CustomerTierRepository tierRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerResponse> getAllCustomers(Pageable pageable) {
        return customerRepository.findAll(pageable)
                .map(CustomerResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Integer id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        return CustomerResponse.fromEntity(customer);
    }

    /**
     * --- NEWLY IMPLEMENTED METHOD ---
     * Creates a new customer account, including their profile.
     * This is an administrative function.
     */
    @Override
    @Transactional
    public CustomerResponse createCustomer(CustomerCreateRequest request) {
        // Check if username or email already exists
        if (profileRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists.");
        }
        if (profileRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists.");
        }

        // 1. Create the Profile entity (for login)
        Profile profile = new Profile();
        profile.setUsername(request.getUsername());
        profile.setEmail(request.getEmail());
        profile.setFullName(request.getFullName());
        profile.setPhone(request.getPhone());
        profile.setAddress(request.getAddress());
        profile.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        profile.setRole(Profile.Role.user); // New accounts are always 'user' role
        Profile savedProfile = profileRepository.save(profile);

        // 2. Create the Customer entity (for business data)
        Customer customer = new Customer();
        customer.setProfile(savedProfile);
        // Default to the base tier if it exists
        tierRepository.findById(1).ifPresent(customer::setTier);

        Customer savedCustomer = customerRepository.save(customer);
        return CustomerResponse.fromEntity(savedCustomer);
    }

    /**
     * --- NEWLY IMPLEMENTED METHOD ---
     * Updates an existing customer's information.
     */
    @Override
    @Transactional
    public CustomerResponse updateCustomer(Integer id, CustomerUpdateRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));

        // Cập nhật thông tin customer
        if (StringUtils.hasText(request.getFullName())) {
            customer.getProfile().setFullName(request.getFullName());
        }
        if (StringUtils.hasText(request.getEmail())) {
            customer.getProfile().setEmail(request.getEmail());
        }
        if (StringUtils.hasText(request.getPhone())) {
            customer.getProfile().setPhone(request.getPhone());
        }
        if (StringUtils.hasText(request.getAddress())) {
            customer.getProfile().setAddress(request.getAddress());
        }
        if (request.getTierId() != null) {
            CustomerTier tier = tierRepository.findById(request.getTierId())
                    .orElseThrow(() -> new ResourceNotFoundException("Customer Tier not found with id: " + request.getTierId()));
            customer.setTier(tier);
        }

        // Saving the customer will also persist changes to the related profile
        Customer updatedCustomer = customerRepository.save(customer);
        return CustomerResponse.fromEntity(updatedCustomer);
    }

    /**
     * --- NEWLY IMPLEMENTED METHOD ---
     * Deletes a customer account.
     */
    @Override
    @Transactional
    public void deleteCustomer(Integer id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));

        // Delete the profile. The customer record will be deleted automatically
        // because of the ON DELETE CASCADE constraint in the database.
        profileRepository.delete(customer.getProfile());
    }
}