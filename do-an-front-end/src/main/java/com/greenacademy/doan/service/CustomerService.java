package com.greenacademy.doan.service;

import com.greenacademy.doan.model.request.CustomerCreateRequest;
import com.greenacademy.doan.model.request.CustomerUpdateRequest;
import com.greenacademy.doan.model.response.CustomerResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerService {

    /**
     * Gets a paginated list of all customers.
     */
    Page<CustomerResponse> getAllCustomers(Pageable pageable);

    /**
     * Gets the details of a single customer by their ID.
     */
    CustomerResponse getCustomerById(Integer id);

    /**
     * --- ADD THIS METHOD ---
     * Creates a new customer account.
     */
    CustomerResponse createCustomer(CustomerCreateRequest request);

    /**
     * --- ADD THIS METHOD ---
     * Updates an existing customer's information.
     */
    CustomerResponse updateCustomer(Integer id, CustomerUpdateRequest request);

    /**
     * --- ADD THIS METHOD ---
     * Deletes a customer account.
     */
    void deleteCustomer(Integer id);
}