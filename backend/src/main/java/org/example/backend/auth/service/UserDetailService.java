
package org.example.backend.auth.service;

import java.util.List;

import org.example.backend.auth.CustomUserDetails;
import org.example.backend.register.entity.Users;
import org.example.backend.register.repository.UserRepo;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailService implements UserDetailsService {

    private final UserRepo userRepo;

    public UserDetailService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        Users user = userRepo
                .findByEmailOrPhoneNumberAndDeletedAtIsNull(
                        username, username
                )
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found"
                        )
                );

        return new CustomUserDetails(user);


    }

    public UserDetails loadUserById(Long userId) {

        Users user = userRepo
                .findByIdAndDeletedAtIsNull(userId)
                .filter(u -> u.getDeletedAt() == null)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found")
                );

        return new CustomUserDetails(user);
    }

}
