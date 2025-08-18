package com.greenacademy.doan.api;

import com.greenacademy.doan.domain.Profile;
import com.greenacademy.doan.exception.ResourceNotFoundException;
import com.greenacademy.doan.model.response.LoyaltyResponse;
import com.greenacademy.doan.model.response.LoyaltyTransactionResponse;
import com.greenacademy.doan.repository.ProfileRepository;
import com.greenacademy.doan.service.LoyaltyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/loyalty")
@CrossOrigin(origins = "*")
public class LoyaltyController {

    @Autowired
    private LoyaltyService loyaltyService;
    
    @Autowired
    private ProfileRepository profileRepository;
    


    @GetMapping("/customers/{profileId}")
    @PreAuthorize("hasAuthority('admin') or hasAuthority('staff')")
    public ResponseEntity<LoyaltyResponse> getCustomerLoyalty(@PathVariable Integer profileId) {
        try {
            System.out.println("=== Controller: Starting request for profile: " + profileId + " ===");
            
            if (profileId == null) {
                System.err.println("Profile ID is null");
                return ResponseEntity.badRequest().body(null);
            }
            
            System.out.println("Controller: Calling loyaltyService.getCustomerLoyalty...");
            LoyaltyResponse response = loyaltyService.getCustomerLoyalty(profileId);
            
            System.out.println("Controller: Service call successful");
            System.out.println("Controller: Response details - ID: " + response.getLoyaltyId() + 
                             ", Customer: " + response.getCustomerName() + 
                             ", Points: " + response.getCurrentPoints());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("=== Controller Error ===");
            System.err.println("Profile ID: " + profileId);
            System.err.println("Error: " + e.getMessage());
            System.err.println("Error type: " + e.getClass().getSimpleName());
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }

    @GetMapping("/my-loyalty")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<LoyaltyResponse> getMyLoyalty() {
        try {
            // Lấy profile ID từ authentication context
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            Profile currentProfile = profileRepository.findByUsername(username)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found. Please log in again."));
            
            // Gọi service để lấy loyalty info
            LoyaltyResponse response = loyaltyService.getCustomerLoyalty(currentProfile.getId());
            return ResponseEntity.ok(response);
            
        } catch (ResourceNotFoundException e) {
            System.err.println("User not found: " + e.getMessage());
            return ResponseEntity.status(404).body(null);
        } catch (Exception e) {
            System.err.println("Error getting my loyalty: " + e.getMessage());
            return ResponseEntity.status(500).body(null);
        }
    }

    @GetMapping("/transactions")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Page<LoyaltyTransactionResponse>> getAllTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer customerId,
            @RequestParam(required = false) String transactionType,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        
        Pageable pageable = Pageable.ofSize(size).withPage(page);
        Page<LoyaltyTransactionResponse> transactions = loyaltyService.getTransactions(
                pageable, customerId, transactionType, from, to);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/transactions/{transactionId}")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<LoyaltyTransactionResponse> getTransactionById(@PathVariable Long transactionId) {
        return ResponseEntity.ok(loyaltyService.getTransactionById(transactionId));
    }

    @PostMapping("/add-points")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<LoyaltyTransactionResponse> addPoints(@RequestBody Map<String, Object> request) {
        Integer profileId = (Integer) request.get("customerId"); // Frontend vẫn gửi customerId nhưng thực ra là profileId
        Integer points = (Integer) request.get("points");
        String reason = (String) request.get("reason");
        return ResponseEntity.ok(loyaltyService.addPoints(profileId, points, reason));
    }

    @PostMapping("/deduct-points")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<LoyaltyTransactionResponse> deductPoints(@RequestBody Map<String, Object> request) {
        Integer profileId = (Integer) request.get("customerId"); // Frontend vẫn gửi customerId nhưng thực ra là profileId
        Integer points = (Integer) request.get("points");
        String reason = (String) request.get("reason");
        return ResponseEntity.ok(loyaltyService.deductPoints(profileId, points, reason));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Map<String, Object>> getLoyaltyStats() {
        return ResponseEntity.ok(loyaltyService.getLoyaltyStats());
    }

    @GetMapping("/top-customers")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<List<LoyaltyResponse>> getTopCustomers(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(loyaltyService.getTopCustomers(limit));
    }










} 