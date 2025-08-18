package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;

public interface CustomerRepository extends JpaRepository<Customer, Integer> {

    // Đếm số profile có role là 'user' (khách hàng)
    @Query("SELECT COUNT(p) FROM Profile p WHERE p.role = 'user'")
    long countCustomerProfiles();

    @Query("SELECT new com.greenacademy.doan.model.response.CustomerSimpleResponse(c.id, p.fullName, p.email) FROM Customer c JOIN c.profile p WHERE p.role = 'user'")
    List<com.greenacademy.doan.model.response.CustomerSimpleResponse> findAllCustomerSimpleResponses();

    Optional<Customer> findByProfileUsername(String username);
    Optional<Customer> findByProfile_Id(Integer profileId);

}
