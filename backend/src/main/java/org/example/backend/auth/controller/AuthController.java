
package org.example.backend.auth.controller;

import org.example.backend.auth.CustomUserDetails;
import org.example.backend.auth.dto.AuthRequestDTO;
import org.example.backend.auth.dto.AuthResponseDTO;
import org.example.backend.auth.util.JwtUtils;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/alanam-billing/auth")
@CrossOrigin(origins = {
        "http://localhost:5173",
        "http://127.0.0.1:5173"
})
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtUtils jwtUtils) {

        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
    }


    @PostMapping("/login")
    public AuthResponseDTO generateToken(
            @RequestBody AuthRequestDTO authRequestDTO) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                authRequestDTO.getUsername(),
                                authRequestDTO.getPassword()
                        )
                );

        CustomUserDetails customUserDetails =
                (CustomUserDetails) authentication.getPrincipal();

        Long id = customUserDetails.getId();

        String token = jwtUtils.generateToken(id);

        String role = authentication.getAuthorities()
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("User role not found"))
                .getAuthority()
                .replace("ROLE_", "");

        return new AuthResponseDTO(token, role);
    }


    // JWT Testing API
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/test")
    public String test() {

        return "Successfully working JWT authentication!";
    }
}
