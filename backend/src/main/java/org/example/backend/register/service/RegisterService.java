package org.example.backend.register.service;

import org.example.backend.register.dto.RegisterRequestDTO;
import org.example.backend.register.entity.Users;
import org.example.backend.register.repository.UserRepo;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RegisterService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Users registerUser(RegisterRequestDTO requestDTO) {

        String email = requestDTO.getEmail().trim().toLowerCase();
        String phone = requestDTO.getPhoneNumber().trim();

        if (userRepo.findActiveUserByEmailOrPhone(email).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }

        if (userRepo.findActiveUserByEmailOrPhone(phone).isPresent()) {
            throw new IllegalArgumentException("Phone number already registered");
        }

        Users user = new Users();

        user.setFullName(requestDTO.getFullName().trim());
        user.setEmail(email);

        user.setPassword(
                passwordEncoder.encode(requestDTO.getPassword())
        );

        user.setPhoneNumber(phone);

        user.setPinNumber(
                passwordEncoder.encode(requestDTO.getPinNumber())
        );

        user.setRole(requestDTO.getRole());

        return userRepo.save(user);
    }
}