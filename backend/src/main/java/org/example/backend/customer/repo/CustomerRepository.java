package org.example.backend.customer.repo;

import org.example.backend.customer.entity.Customer;
import org.example.backend.customer.entity.CustomerStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findByStatus(CustomerStatus status);

    List<Customer> findByShopNameContainingIgnoreCase(String shopName);

    List<Customer> findByPhoneNumberContaining(String phoneNumber);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByGstNumber(String gstNumber);
}