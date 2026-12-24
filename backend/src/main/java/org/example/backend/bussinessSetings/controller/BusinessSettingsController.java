
package org.example.backend.bussinessSetings.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.example.backend.bussinessSetings.dto.BusinessSettingsRequest;
import org.example.backend.bussinessSetings.dto.BusinessSettingsResponse;
import org.example.backend.bussinessSetings.service.BusinessSettingsService;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/alanam-billing/business-settings")
@RequiredArgsConstructor
public class BusinessSettingsController {

    private final BusinessSettingsService service;

    // CREATE BUSINESS PROFILE - FIRST TIME ONLY
    @PostMapping
    public ResponseEntity<BusinessSettingsResponse> createBusinessSettings(
            @Valid @RequestBody BusinessSettingsRequest request) {

        return ResponseEntity.ok(
                service.createBusinessSettings(request)
        );
    }

    // GET BUSINESS PROFILE
    @GetMapping("/active")
    public ResponseEntity<BusinessSettingsResponse> getActiveBusinessSettings() {

        return ResponseEntity.ok(
                service.getActiveBusinessSettings()
        );
    }

    // UPDATE BUSINESS PROFILE
    @PutMapping("/active")
    public ResponseEntity<BusinessSettingsResponse> updateBusinessSettings(
            @Valid @RequestBody BusinessSettingsRequest request) {

        return ResponseEntity.ok(
                service.updateBusinessSettings(request)
        );
    }

    // UPLOAD OR REPLACE BUSINESS LOGO
    @PostMapping(
            value = "/active/logo",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<BusinessSettingsResponse> uploadBusinessLogo(
            @RequestParam("file") MultipartFile file) {

        return ResponseEntity.ok(
                service.uploadBusinessLogo(file)
        );
    }

    // DELETE BUSINESS LOGO
    @DeleteMapping("/active/logo")
    public ResponseEntity<BusinessSettingsResponse> deleteBusinessLogo() {

        return ResponseEntity.ok(
                service.deleteBusinessLogo()
        );
    }
}
