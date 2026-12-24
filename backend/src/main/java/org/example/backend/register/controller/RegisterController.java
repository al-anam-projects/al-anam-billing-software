package org.example.backend.register.controller;

import jakarta.validation.Valid;

import org.example.backend.register.dto.RegisterRequestDTO;
import org.example.backend.register.service.RegisterService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/alanam-billing")
public class RegisterController {

    private final RegisterService registerService;

    public RegisterController(RegisterService registerService) {
        this.registerService = registerService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/register")
    public ResponseEntity<?> registerNewUser(
            @Valid @RequestBody RegisterRequestDTO requestDTO) {

        var user = registerService.registerUser(requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("User registered successfully");
    }
}