
package org.example.backend.customer.repo;

import org.example.backend.customer.entity.Customer;
import org.example.backend.customer.entity.CustomerStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Get customers by status
    List<Customer> findByStatus(CustomerStatus status);

    // Search by shop name
    List<Customer> findByShopNameContainingIgnoreCase(String shopName);

    // Search by phone number
    List<Customer> findByPhoneNumberContaining(String phoneNumber);

    // Check duplicate phone number during creation
    boolean existsByPhoneNumber(String phoneNumber);

    // Check duplicate GST number during creation
    boolean existsByGstNumber(String gstNumber);

    // Check duplicate phone number during update, excluding current customer
    boolean existsByPhoneNumberAndIdNot(String phoneNumber, Long id);

    // Check duplicate GST number during update, excluding current customer
    boolean existsByGstNumberAndIdNot(String gstNumber, Long id);

    // Search by shop name OR phone number
    List<Customer> findByShopNameContainingIgnoreCaseOrPhoneNumberContaining(
            String shopName,
            String phoneNumber
    );
}
