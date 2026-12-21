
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

import java.util.List;

@RestController
@RequestMapping("/api/alanam-billing/business-settings")

@RequiredArgsConstructor
public class BusinessSettingsController {

    private final BusinessSettingsService service;


    // CREATE BUSINESS SETTINGS

    @PostMapping
    public ResponseEntity<BusinessSettingsResponse> createBusinessSettings(
            @Valid @RequestBody BusinessSettingsRequest request) {

        return ResponseEntity.ok(
                service.createBusinessSettings(request)
        );
    }


    // GET ALL BUSINESS SETTINGS

    @GetMapping
    public ResponseEntity<List<BusinessSettingsResponse>> getAllBusinessSettings() {

        return ResponseEntity.ok(
                service.getAllBusinessSettings()
        );
    }


    // GET ACTIVE BUSINESS SETTINGS

    @GetMapping("/active")
    public ResponseEntity<BusinessSettingsResponse> getActiveBusinessSettings() {

        return ResponseEntity.ok(
                service.getActiveBusinessSettings()
        );
    }


    // GET BUSINESS SETTINGS BY ID

    @GetMapping("/{id}")
    public ResponseEntity<BusinessSettingsResponse> getBusinessSettingsById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.getBusinessSettingsById(id)
        );
    }


    // UPDATE BUSINESS SETTINGS

    @PutMapping("/{id}")
    public ResponseEntity<BusinessSettingsResponse> updateBusinessSettings(
            @PathVariable Long id,
            @Valid @RequestBody BusinessSettingsRequest request) {

        return ResponseEntity.ok(
                service.updateBusinessSettings(id, request)
        );
    }


    // UPLOAD BUSINESS LOGO

    @PostMapping(
            value = "/{id}/logo",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<BusinessSettingsResponse> uploadBusinessLogo(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {

        return ResponseEntity.ok(
                service.uploadBusinessLogo(id, file)
        );
    }


    // DELETE BUSINESS LOGO

    @DeleteMapping("/{id}/logo")
    public ResponseEntity<BusinessSettingsResponse> deleteBusinessLogo(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.deleteBusinessLogo(id)
        );
    }
}
