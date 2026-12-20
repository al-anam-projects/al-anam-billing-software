package org.example.backend.customer.service;

import lombok.RequiredArgsConstructor;

import org.example.backend.customer.dto.CustomerRequest;
import org.example.backend.customer.dto.CustomerUpdateRequest;
import org.example.backend.customer.dto.CustomerResponse;

import org.example.backend.customer.entity.Customer;
import org.example.backend.customer.entity.CustomerStatus;

import org.example.backend.customer.repo.CustomerRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    // CREATE CUSTOMER
    public CustomerResponse createCustomer(CustomerRequest request) {

        String phoneNumber = request.getPhoneNumber().trim();

        if (customerRepository.existsByPhoneNumber(phoneNumber)) {
            throw new RuntimeException("Phone number already exists");
        }

        Customer customer = new Customer();

        customer.setCustomerType(request.getCustomerType());
        customer.setShopName(request.getShopName().trim());
        customer.setOwnerName(request.getOwnerName());
        customer.setPhoneNumber(phoneNumber);
        customer.setAlternatePhoneNumber(request.getAlternatePhoneNumber());
        customer.setAddress(request.getAddress());
        customer.setCity(request.getCity());
        customer.setDistrict(request.getDistrict());
        customer.setState(request.getState());
        customer.setPincode(request.getPincode());
        customer.setGstNumber(request.getGstNumber());
        customer.setStatus(CustomerStatus.ACTIVE);

        Customer savedCustomer = customerRepository.save(customer);

        return mapToResponse(savedCustomer);
    }

    // GET ALL ACTIVE CUSTOMERS
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {

        return customerRepository.findByStatus(CustomerStatus.ACTIVE)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET CUSTOMER BY ID
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {

        Customer customer = getCustomer(id);

        return mapToResponse(customer);
    }

    // UPDATE CUSTOMER
    public CustomerResponse updateCustomer(
            Long id,
            CustomerUpdateRequest request) {

        Customer customer = getCustomer(id);

        String phoneNumber = request.getPhoneNumber().trim();

        if (!customer.getPhoneNumber().equals(phoneNumber)
                && customerRepository.existsByPhoneNumber(phoneNumber)) {

            throw new RuntimeException("Phone number already exists");
        }

        customer.setCustomerType(request.getCustomerType());
        customer.setShopName(request.getShopName().trim());
        customer.setOwnerName(request.getOwnerName());
        customer.setPhoneNumber(phoneNumber);
        customer.setAlternatePhoneNumber(request.getAlternatePhoneNumber());
        customer.setAddress(request.getAddress());
        customer.setCity(request.getCity());
        customer.setDistrict(request.getDistrict());
        customer.setState(request.getState());
        customer.setPincode(request.getPincode());
        customer.setGstNumber(request.getGstNumber());

        Customer updatedCustomer = customerRepository.save(customer);

        return mapToResponse(updatedCustomer);
    }

    // TOGGLE CUSTOMER STATUS
    public CustomerResponse toggleCustomerStatus(Long id) {

        Customer customer = getCustomer(id);

        if (customer.getStatus() == CustomerStatus.ACTIVE) {
            customer.setStatus(CustomerStatus.INACTIVE);
        } else {
            customer.setStatus(CustomerStatus.ACTIVE);
        }

        Customer updatedCustomer = customerRepository.save(customer);

        return mapToResponse(updatedCustomer);
    }

    // SEARCH CUSTOMERS
    @Transactional(readOnly = true)
    public List<CustomerResponse> searchCustomers(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            throw new RuntimeException("Search keyword is required");
        }

        String searchKeyword = keyword.trim();

        List<Customer> customers =
                customerRepository
                        .findByShopNameContainingIgnoreCase(searchKeyword);

        return customers.stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET CUSTOMER
    private Customer getCustomer(Long id) {

        return customerRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));
    }

    // MAP ENTITY TO RESPONSE
    private CustomerResponse mapToResponse(Customer customer) {

        CustomerResponse response = new CustomerResponse();

        response.setId(customer.getId());
        response.setCustomerType(customer.getCustomerType());
        response.setShopName(customer.getShopName());
        response.setOwnerName(customer.getOwnerName());
        response.setPhoneNumber(customer.getPhoneNumber());
        response.setAlternatePhoneNumber(customer.getAlternatePhoneNumber());
        response.setAddress(customer.getAddress());
        response.setCity(customer.getCity());
        response.setDistrict(customer.getDistrict());
        response.setState(customer.getState());
        response.setPincode(customer.getPincode());
        response.setGstNumber(customer.getGstNumber());
        response.setStatus(customer.getStatus());
        response.setCreatedAt(customer.getCreatedAt());
        response.setUpdatedAt(customer.getUpdatedAt());

        return response;
    }
}