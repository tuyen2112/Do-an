
package com.greenacademy.doan.repository;

import com.greenacademy.doan.domain.Customer;
import com.greenacademy.doan.model.response.CustomerSimpleResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;


public interface CustomerRepository extends JpaRepository<Customer, Integer> {

    // Đếm số profile có role là 'user' (khách hàng)

    @Query("SELECT COUNT(p) FROM Profile p WHERE p.role = 'user'")
    long countCustomerProfiles();


    @Query("SELECT new com.greenacademy.doan.model.response.CustomerSimpleResponse(c.id, p.fullName, p.email) FROM Customer c JOIN c.profile p WHERE p.role = 'user'")
    List<CustomerSimpleResponse> findAllCustomerSimpleResponses();


    Optional<Customer> findByProfileUsername(String username);
    Optional<Customer> findByProfile_Id(Integer profileId);

}
