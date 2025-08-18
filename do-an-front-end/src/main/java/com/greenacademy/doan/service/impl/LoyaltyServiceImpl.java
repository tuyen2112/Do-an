package com.greenacademy.doan.service.impl;

import com.greenacademy.doan.domain.Customer;
import com.greenacademy.doan.domain.CustomerTier;
import com.greenacademy.doan.domain.Loyalty;
import com.greenacademy.doan.domain.LoyaltyTransaction;
import com.greenacademy.doan.domain.Order;
import com.greenacademy.doan.domain.Profile;
import com.greenacademy.doan.model.response.LoyaltyResponse;
import com.greenacademy.doan.model.response.LoyaltyTransactionResponse;
import com.greenacademy.doan.repository.CustomerRepository;
import com.greenacademy.doan.repository.CustomerTierRepository;
import com.greenacademy.doan.repository.LoyaltyRepository;
import com.greenacademy.doan.repository.LoyaltyTransactionRepository;
import com.greenacademy.doan.repository.ProfileRepository;
import com.greenacademy.doan.service.LoyaltyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LoyaltyServiceImpl implements LoyaltyService {

    private final LoyaltyRepository loyaltyRepository;
    private final LoyaltyTransactionRepository loyaltyTransactionRepository;
    private final CustomerTierRepository tierRepository;
    private final CustomerRepository customerRepository;
    private final ProfileRepository profileRepository;

    /**
     * This is the main method for the loyalty system. It's called by OrderService
     * after an order is successfully completed.
     */
    @Override
    @Transactional
    public void addPointsForOrder(Order order) {
        Customer customer = order.getCustomer();
        if (customer == null) {
            return; // Cannot add points without a customer
        }

        // --- STEP 1: CALCULATE POINTS ---
        // Business Rule: 1 point for every 100,000 VND spent on the subtotal.
        int pointsEarned = order.getSubtotalAmount().divide(new BigDecimal("100000"), 0, RoundingMode.FLOOR).intValue();

        if (pointsEarned <= 0) {
            return; // No points earned, do nothing.
        }

        // --- STEP 2: FIND OR CREATE LOYALTY ACCOUNT ---
        Loyalty loyalty = loyaltyRepository.findByCustomer_Id(customer.getId())
                .orElseGet(() -> {
                    Loyalty newLoyalty = new Loyalty();
                    newLoyalty.setCustomer(customer);
                    return loyaltyRepository.save(newLoyalty);
                });

        // --- STEP 3: UPDATE POINTS AND CREATE TRANSACTION LOG ---
        loyalty.setPoints(loyalty.getPoints() + pointsEarned);

        LoyaltyTransaction transaction = new LoyaltyTransaction();
        transaction.setLoyalty(loyalty);
        transaction.setOrder(order);
        transaction.setPointsEarned(pointsEarned);
        transaction.setDescription("Earned points from order #" + order.getOrderId());

        // Add the transaction to the loyalty account's set
        loyalty.getLoyaltyTransactions().add(transaction);

        // --- STEP 4: CHECK FOR TIER UPGRADE ---
        updateCustomerTier(customer, loyalty.getPoints());

        // Save the loyalty account. The transaction and customer updates will be persisted
        // automatically due to cascading and being in the same transaction.
        loyaltyRepository.save(loyalty);
    }

    /**
     * A private helper method to check and update a customer's tier based on their total points.
     */
    private void updateCustomerTier(Customer customer, int currentPoints) {
        // Use the custom repository method to find the highest tier the customer qualifies for
        tierRepository.findFirstByMinPointsLessThanEqualOrderByMinPointsDesc(currentPoints)
                .ifPresent(newTier -> {
                    // Check if the new tier is different from the current tier
                    if (customer.getTier() == null || !customer.getTier().getId().equals(newTier.getId())) {
                        customer.setTier(newTier);
                        // No need to call customerRepository.save() here,
                        // as the customer object is managed by the @Transactional method.
                        // The change will be saved automatically when the transaction commits.
                    }
                });
    }

    @Override
    @Transactional
    public LoyaltyResponse getCustomerLoyalty(Integer profileId) {
        try {
            System.out.println("=== Starting getCustomerLoyalty for profile: " + profileId + " ===");
            
            // Step 1: Check if profile exists and has role 'user'
            System.out.println("Step 1: Checking if profile exists...");
            Profile profile = profileRepository.findById(profileId)
                    .orElseThrow(() -> {
                        System.err.println("Profile not found with id: " + profileId);
                        return new RuntimeException("Profile not found with id: " + profileId);
                    });
            
            if (!Profile.Role.user.equals(profile.getRole())) {
                System.err.println("Profile does not have role 'user': " + profile.getRole());
                throw new RuntimeException("Profile does not have role 'user'");
            }
            
            System.out.println("Profile found: " + profile.getId() + " - " + profile.getFullName());
            
            // Step 2: Find or create customer for this profile
            System.out.println("Step 2: Looking for existing customer...");
            Customer customer = customerRepository.findByProfile_Id(profileId)
                    .orElseGet(() -> {
                        System.out.println("Creating new customer for profile: " + profileId);
                        Customer newCustomer = new Customer();
                        newCustomer.setProfile(profile);
                        
                        // Assign default tier (Bronze)
                        CustomerTier defaultTier = tierRepository.findFirstByMinPointsLessThanEqualOrderByMinPointsDesc(0)
                                .orElse(null);
                        if (defaultTier != null) {
                            newCustomer.setTier(defaultTier);
                            System.out.println("Assigned tier: " + defaultTier.getTierName());
                        }
                        
                        return customerRepository.save(newCustomer);
                    });
            
            System.out.println("Customer found/created: " + customer.getId());
            
            // Step 3: Try to find existing loyalty
            System.out.println("Step 3: Looking for existing loyalty...");
            Loyalty loyalty = loyaltyRepository.findByCustomer_Id(customer.getId())
                    .orElseGet(() -> {
                        System.out.println("Creating new loyalty for customer: " + customer.getId());
                        Loyalty newLoyalty = new Loyalty();
                        newLoyalty.setCustomer(customer);
                        newLoyalty.setPoints(0);
                        return loyaltyRepository.save(newLoyalty);
                    });
            
            System.out.println("Loyalty found/created: " + loyalty.getId() + " with points: " + loyalty.getPoints());
            
            // Step 4: Create response
            System.out.println("Step 4: Creating response...");
            try {
                LoyaltyResponse response = LoyaltyResponse.fromEntity(loyalty);
                System.out.println("Response created successfully");
                return response;
            } catch (Exception e) {
                System.err.println("Error creating response: " + e.getMessage());
                e.printStackTrace();
                throw e;
            }
            
        } catch (Exception e) {
            System.err.println("=== FATAL ERROR in getCustomerLoyalty ===");
            System.err.println("Profile ID: " + profileId);
            System.err.println("Error: " + e.getMessage());
            System.err.println("Error type: " + e.getClass().getSimpleName());
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LoyaltyTransactionResponse> getTransactions(Pageable pageable, Integer customerId, 
                                                          String transactionType, String from, String to) {
        if (customerId != null && from != null && to != null) {
            return loyaltyTransactionRepository
                    .findByLoyalty_Customer_IdAndTransactionDateBetweenOrderByTransactionDateDesc(
                            customerId, Instant.parse(from), Instant.parse(to), pageable)
                    .map(LoyaltyTransactionResponse::fromEntity);
        } else if (customerId != null) {
            return loyaltyTransactionRepository
                    .findByLoyalty_Customer_IdOrderByTransactionDateDesc(customerId, pageable)
                    .map(LoyaltyTransactionResponse::fromEntity);
        } else if (from != null && to != null) {
            return loyaltyTransactionRepository
                    .findByTransactionDateBetweenOrderByTransactionDateDesc(
                            Instant.parse(from), Instant.parse(to), pageable)
                    .map(LoyaltyTransactionResponse::fromEntity);
        } else {
            return loyaltyTransactionRepository
                    .findAllByOrderByTransactionDateDesc(pageable)
                    .map(LoyaltyTransactionResponse::fromEntity);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public LoyaltyTransactionResponse getTransactionById(Long transactionId) {
        LoyaltyTransaction transaction = loyaltyTransactionRepository.findById(transactionId.intValue())
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
        return LoyaltyTransactionResponse.fromEntity(transaction);
    }

    @Override
    @Transactional
    public LoyaltyTransactionResponse addPoints(Integer profileId, Integer points, String reason) {
        // Tìm customer bằng profileId
        Customer customer = customerRepository.findByProfile_Id(profileId)
                .orElseThrow(() -> new RuntimeException("Customer not found for profile: " + profileId));
        
        Loyalty loyalty = loyaltyRepository.findByCustomer_Id(customer.getId())
                .orElseGet(() -> {
                    // Tạo loyalty record mới nếu chưa có
                    Loyalty newLoyalty = new Loyalty();
                    newLoyalty.setCustomer(customer);
                    newLoyalty.setPoints(0);
                    return loyaltyRepository.save(newLoyalty);
                });
        
        loyalty.setPoints(loyalty.getPoints() + points);
        
        LoyaltyTransaction transaction = new LoyaltyTransaction();
        transaction.setLoyalty(loyalty);
        transaction.setPointsEarned(points);
        transaction.setDescription(reason);
        transaction.setTransactionDate(Instant.now());
        
        loyaltyTransactionRepository.save(transaction);
        loyaltyRepository.save(loyalty);
        
        return LoyaltyTransactionResponse.fromEntity(transaction);
    }

    @Override
    @Transactional
    public LoyaltyTransactionResponse deductPoints(Integer profileId, Integer points, String reason) {
        // Tìm customer bằng profileId
        Customer customer = customerRepository.findByProfile_Id(profileId)
                .orElseThrow(() -> new RuntimeException("Customer not found for profile: " + profileId));
        
        Loyalty loyalty = loyaltyRepository.findByCustomer_Id(customer.getId())
                .orElseGet(() -> {
                    // Tạo loyalty record mới nếu chưa có
                    Loyalty newLoyalty = new Loyalty();
                    newLoyalty.setCustomer(customer);
                    newLoyalty.setPoints(0);
                    return loyaltyRepository.save(newLoyalty);
                });
        
        if (loyalty.getPoints() < points) {
            throw new RuntimeException("Insufficient points");
        }
        
        loyalty.setPoints(loyalty.getPoints() - points);
        
        LoyaltyTransaction transaction = new LoyaltyTransaction();
        transaction.setLoyalty(loyalty);
        transaction.setPointsEarned(-points);
        transaction.setDescription(reason);
        transaction.setTransactionDate(Instant.now());
        
        loyaltyTransactionRepository.save(transaction);
        loyaltyRepository.save(loyalty);
        
        return LoyaltyTransactionResponse.fromEntity(transaction);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getLoyaltyStats() {
        long totalCustomers = loyaltyRepository.count();
        long totalTransactions = loyaltyTransactionRepository.count();
        long totalPoints = loyaltyRepository.findAll().stream()
                .mapToInt(Loyalty::getPoints)
                .sum();
        
        return Map.of(
            "totalCustomers", totalCustomers,
            "totalTransactions", totalTransactions,
            "totalPoints", totalPoints,
            "averagePoints", totalCustomers > 0 ? totalPoints / totalCustomers : 0
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoyaltyResponse> getTopCustomers(int limit) {
        System.out.println("=== getTopCustomers called with limit: " + limit + " ===");
        
        try {
            // Sử dụng native query để đảm bảo lấy đúng top customers
            List<Loyalty> topLoyalties = loyaltyRepository.findTopCustomersNative(limit);
            
            System.out.println("Found " + topLoyalties.size() + " loyalty records");
            
            List<LoyaltyResponse> responses = topLoyalties.stream()
                    .map(loyalty -> {
                        try {
                            System.out.println("Processing loyalty ID: " + loyalty.getId() + " with points: " + loyalty.getPoints());
                            return LoyaltyResponse.fromEntity(loyalty);
                        } catch (Exception e) {
                            System.err.println("Error processing loyalty " + loyalty.getId() + ": " + e.getMessage());
                            throw e;
                        }
                    })
                    .collect(java.util.stream.Collectors.toList());
            
            System.out.println("Successfully created " + responses.size() + " responses");
            return responses;
            
        } catch (Exception e) {
            System.err.println("Error in getTopCustomers: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    @Transactional
    public void initializeLoyalty() {
        System.out.println("=== Starting loyalty initialization ===");
        
        try {
            // Lấy tất cả customers
            List<Customer> allCustomers = customerRepository.findAll();
            System.out.println("Found " + allCustomers.size() + " customers");
            
            int createdCount = 0;
            int existingCount = 0;
            
            for (Customer customer : allCustomers) {
                // Kiểm tra xem customer đã có loyalty chưa
                Optional<Loyalty> existingLoyalty = loyaltyRepository.findByCustomer_Id(customer.getId());
                
                if (existingLoyalty.isEmpty()) {
                    // Tạo loyalty mới
                    Loyalty newLoyalty = new Loyalty();
                    newLoyalty.setCustomer(customer);
                    newLoyalty.setPoints(0);
                    loyaltyRepository.save(newLoyalty);
                    createdCount++;
                    System.out.println("Created loyalty for customer: " + customer.getId());
                } else {
                    existingCount++;
                    System.out.println("Loyalty already exists for customer: " + customer.getId());
                }
            }
            
            System.out.println("=== Loyalty initialization completed ===");
            System.out.println("Created: " + createdCount + " new loyalty records");
            System.out.println("Existing: " + existingCount + " loyalty records");
            
        } catch (Exception e) {
            System.err.println("Error in initializeLoyalty: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }


}