
package org.example.backend.customer.service;

import org.example.backend.customer.dto.CustomerRequest;
import org.example.backend.customer.dto.CustomerResponse;
import org.example.backend.customer.dto.CustomerUpdateRequest;
import org.example.backend.customer.entity.Customer;
import org.example.backend.customer.entity.CustomerStatus;
import org.example.backend.customer.repo.CustomerRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // CREATE CUSTOMER
    public CustomerResponse createCustomer(CustomerRequest request) {

        String phoneNumber = normalize(request.getPhoneNumber());
        String gstNumber = normalizeGst(request.getGstNumber());

        if (customerRepository.existsByPhoneNumber(phoneNumber)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Phone number already exists"
            );
        }

        if (gstNumber != null &&
                customerRepository.existsByGstNumber(gstNumber)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "GST number already exists"
            );
        }

        Customer customer = new Customer();

        customer.setCustomerType(request.getCustomerType());
        customer.setShopName(normalize(request.getShopName()));
        customer.setOwnerName(normalize(request.getOwnerName()));
        customer.setPhoneNumber(phoneNumber);
        customer.setAlternatePhoneNumber(normalize(request.getAlternatePhoneNumber()));
        customer.setAddress(normalize(request.getAddress()));
        customer.setCity(normalize(request.getCity()));
        customer.setDistrict(normalize(request.getDistrict()));
        customer.setState(normalize(request.getState()));
        customer.setPincode(normalize(request.getPincode()));
        customer.setGstNumber(gstNumber);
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
            CustomerUpdateRequest request
    ) {

        Customer customer = getCustomer(id);

        String phoneNumber = normalize(request.getPhoneNumber());
        String gstNumber = normalizeGst(request.getGstNumber());

        // Check duplicate phone, excluding current customer
        if (customerRepository.existsByPhoneNumberAndIdNot(
                phoneNumber,
                id
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Phone number already exists"
            );
        }

        // Check duplicate GST, excluding current customer
        if (gstNumber != null &&
                customerRepository.existsByGstNumberAndIdNot(
                        gstNumber,
                        id
                )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "GST number already exists"
            );
        }

        customer.setCustomerType(request.getCustomerType());
        customer.setShopName(normalize(request.getShopName()));
        customer.setOwnerName(normalize(request.getOwnerName()));
        customer.setPhoneNumber(phoneNumber);
        customer.setAlternatePhoneNumber(normalize(request.getAlternatePhoneNumber()));
        customer.setAddress(normalize(request.getAddress()));
        customer.setCity(normalize(request.getCity()));
        customer.setDistrict(normalize(request.getDistrict()));
        customer.setState(normalize(request.getState()));
        customer.setPincode(normalize(request.getPincode()));
        customer.setGstNumber(gstNumber);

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

    // SEARCH BY SHOP NAME OR PHONE NUMBER
    @Transactional(readOnly = true)
    public List<CustomerResponse> searchCustomers(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search keyword is required"
            );
        }

        String searchKeyword = keyword.trim();

        return customerRepository
                .findByShopNameContainingIgnoreCaseOrPhoneNumberContaining(
                        searchKeyword,
                        searchKeyword
                )
                .stream()
                .filter(customer ->
                        customer.getStatus() == CustomerStatus.ACTIVE
                )
                .map(this::mapToResponse)
                .toList();
    }

    // GET CUSTOMER OR THROW 404
    private Customer getCustomer(Long id) {

        return customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"
                ));
    }

    // NORMALIZE STRING VALUES
    private String normalize(String value) {

        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return value.trim();
    }

    // NORMALIZE GST NUMBER
    private String normalizeGst(String gstNumber) {

        if (gstNumber == null || gstNumber.trim().isEmpty()) {
            return null;
        }

        return gstNumber.trim().toUpperCase(Locale.ROOT);
    }

    // MAP ENTITY TO RESPONSE DTO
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

        // GST DETAILS
        response.setGstNumber(customer.getGstNumber());
        response.setGstStateCode(customer.getGstStateCode());

        response.setStatus(customer.getStatus());
        response.setCreatedAt(customer.getCreatedAt());
        response.setUpdatedAt(customer.getUpdatedAt());

        return response;
    }
}
