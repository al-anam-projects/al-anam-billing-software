package org.example.backend.auth.service;

import org.example.backend.auth.dto.PinAuthRequestDTO;
import org.example.backend.register.entity.Users;
import org.example.backend.register.repository.UserRepo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PinAuthService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    public PinAuthService(
            UserRepo userRepo,
            PasswordEncoder passwordEncoder) {

        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    // Check PIN-based login
    public Users authenticateWithPin(
            PinAuthRequestDTO pinAuthRequestDTO) {

        String phone = pinAuthRequestDTO.getPhone();
        String pin = pinAuthRequestDTO.getPin();

        Users user = userRepo
                .findByPhoneNumberAndDeletedAtIsNull(phone)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (!passwordEncoder.matches(pin, user.getPinNumber())) {
            throw new RuntimeException("Invalid PIN Number");
        }

        return user;
    }
}