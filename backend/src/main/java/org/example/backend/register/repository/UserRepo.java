
package org.example.backend.register.repository;

import org.example.backend.register.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepo extends JpaRepository<Users, Long> {

    // Find active user by email
    Optional<Users> findByEmailOrPhoneNumberAndDeletedAtIsNull(String email,String phoneNumber);

    // Find all inactive users
    List<Users> findByDeletedAtIsNotNull();

    // Find active user by phone number
    Optional<Users> findByPhoneNumberAndDeletedAtIsNull(String phoneNumber);

    Optional<Users> findByIdAndDeletedAtIsNull(Long id);

    @Query("""
    SELECT u FROM Users u
    WHERE (u.email = :value OR u.phoneNumber = :value)
    AND u.deletedAt IS NULL
""")
    Optional<Users> findActiveUserByEmailOrPhone(@Param("value") String value);
}
