
package org.example.backend.auth.controller;

import org.example.backend.auth.dto.AuthResponseDTO;
import org.example.backend.auth.dto.PinAuthRequestDTO;
import org.example.backend.auth.service.PinAuthService;
import org.example.backend.auth.util.JwtUtils;
import org.example.backend.register.entity.Users;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/alanam-billing/auth")
@CrossOrigin(origins = {
        "http://localhost:5173",
        "http://127.0.0.1:5173"
})
public class PinAuthController {

    private final PinAuthService pinAuthService;
    private final JwtUtils jwtUtils;

    public PinAuthController(
            PinAuthService pinAuthService,
            JwtUtils jwtUtils) {

        this.pinAuthService = pinAuthService;
        this.jwtUtils = jwtUtils;
    }

    @PostMapping("/pin-auth")
    public AuthResponseDTO generateToken(
            @RequestBody PinAuthRequestDTO pinAuthRequestDTO) {

        Users user =
                pinAuthService.authenticateWithPin(pinAuthRequestDTO);

        String token = jwtUtils.generateToken(user.getId());

        String role = user.getRole().name();

        return new AuthResponseDTO(token, role);
    }
}
