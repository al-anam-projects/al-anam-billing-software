
package org.example.backend.bussinessSetings.service;

import lombok.RequiredArgsConstructor;

import org.example.backend.bussinessSetings.dto.BusinessSettingsRequest;
import org.example.backend.bussinessSetings.dto.BusinessSettingsResponse;
import org.example.backend.bussinessSetings.entity.BusinessSettings;
import org.example.backend.bussinessSetings.repo.BusinessSettingsRepository;
import org.example.backend.config.CloudinaryService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class BusinessSettingsService {

    private final BusinessSettingsRepository repository;
    private final CloudinaryService cloudinaryService;

    // CREATE BUSINESS PROFILE - FIRST TIME ONLY
    @Transactional
    public BusinessSettingsResponse createBusinessSettings(
            BusinessSettingsRequest request) {

        // Prevent creating another business profile
        if (repository.count() > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Business profile already exists. Please update it."
            );
        }

        BusinessSettings settings = new BusinessSettings();

        mapRequestToEntity(request, settings);

        settings.setStatus(true);

        BusinessSettings saved = repository.save(settings);

        return mapToResponse(saved);
    }

    // GET ACTIVE BUSINESS PROFILE
    @Transactional(readOnly = true)
    public BusinessSettingsResponse getActiveBusinessSettings() {

        BusinessSettings settings = repository.findFirstByStatusTrue()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Business profile not found. Please create it first."
                ));

        return mapToResponse(settings);
    }

    // UPDATE EXISTING BUSINESS PROFILE
    @Transactional
    public BusinessSettingsResponse updateBusinessSettings(
            BusinessSettingsRequest request) {

        BusinessSettings settings = repository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Business profile not found. Please create it first."
                ));

        mapRequestToEntity(request, settings);

        settings.setStatus(true);

        BusinessSettings updated = repository.save(settings);

        return mapToResponse(updated);
    }

    // UPLOAD OR REPLACE BUSINESS LOGO
    @Transactional
    public BusinessSettingsResponse uploadBusinessLogo(
            MultipartFile file) {

        BusinessSettings settings = getExistingBusiness();

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select a logo image"
            );
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !contentType.startsWith("image/")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only image files are allowed"
            );
        }

        String oldPublicId = settings.getLogoPublicId();

        // Upload new logo
        Map<String, Object> uploadResult =
                cloudinaryService.uploadImage(
                        file,
                        "alanam-vylux/business-logos"
                );

        if (uploadResult == null ||
                uploadResult.get("url") == null ||
                uploadResult.get("publicId") == null) {

            throw new RuntimeException(
                    "Business logo upload failed"
            );
        }

        String newLogoUrl = uploadResult.get("url").toString();

        String newPublicId =
                uploadResult.get("publicId").toString();

        // Update database with new logo
        settings.setLogoUrl(newLogoUrl);
        settings.setLogoPublicId(newPublicId);

        BusinessSettings updated = repository.save(settings);

        // Delete old logo after successful replacement
        if (oldPublicId != null && !oldPublicId.isBlank()) {
            cloudinaryService.deleteImage(oldPublicId);
        }

        return mapToResponse(updated);
    }

    // DELETE BUSINESS LOGO ONLY
    @Transactional
    public BusinessSettingsResponse deleteBusinessLogo() {

        BusinessSettings settings = getExistingBusiness();

        String publicId = settings.getLogoPublicId();

        settings.setLogoUrl(null);
        settings.setLogoPublicId(null);

        BusinessSettings updated = repository.save(settings);

        if (publicId != null && !publicId.isBlank()) {
            cloudinaryService.deleteImage(publicId);
        }

        return mapToResponse(updated);
    }

    // GET EXISTING BUSINESS
    private BusinessSettings getExistingBusiness() {

        return repository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Business profile not found. Please create it first."
                ));
    }

    // MAP REQUEST TO ENTITY
    private void mapRequestToEntity(
            BusinessSettingsRequest request,
            BusinessSettings settings) {

        settings.setBusinessName(request.getBusinessName());
        settings.setBusinessType(request.getBusinessType());
        settings.setBusinessAddress(request.getBusinessAddress());

        settings.setCity(request.getCity());
        settings.setDistrict(request.getDistrict());
        settings.setState(request.getState());
        settings.setStateCode(request.getStateCode());
        settings.setPincode(request.getPincode());

        settings.setPhoneNumber(request.getPhoneNumber());
        settings.setAlternatePhoneNumber(
                request.getAlternatePhoneNumber()
        );
        settings.setEmail(request.getEmail());

        settings.setGstNumber(request.getGstNumber());
        settings.setGstRegistrationType(
                request.getGstRegistrationType()
        );

        settings.setBankName(request.getBankName());
        settings.setAccountHolderName(
                request.getAccountHolderName()
        );
        settings.setAccountNumber(request.getAccountNumber());
        settings.setIfscCode(request.getIfscCode());
        settings.setBranchName(request.getBranchName());
        settings.setUpiId(request.getUpiId());

        settings.setInvoiceNotes(request.getInvoiceNotes());
        settings.setTermsAndConditions(
                request.getTermsAndConditions()
        );
        settings.setAuthorizedPersonName(
                request.getAuthorizedPersonName()
        );
    }

    // MAP ENTITY TO RESPONSE
    private BusinessSettingsResponse mapToResponse(
            BusinessSettings settings) {

        BusinessSettingsResponse response =
                new BusinessSettingsResponse();

        response.setId(settings.getId());

        response.setBusinessName(settings.getBusinessName());
        response.setBusinessType(settings.getBusinessType());
        response.setBusinessAddress(settings.getBusinessAddress());

        response.setCity(settings.getCity());
        response.setDistrict(settings.getDistrict());
        response.setState(settings.getState());
        response.setStateCode(settings.getStateCode());
        response.setPincode(settings.getPincode());

        response.setPhoneNumber(settings.getPhoneNumber());
        response.setAlternatePhoneNumber(
                settings.getAlternatePhoneNumber()
        );
        response.setEmail(settings.getEmail());

        response.setGstNumber(settings.getGstNumber());
        response.setGstRegistrationType(
                settings.getGstRegistrationType()
        );

        response.setLogoUrl(settings.getLogoUrl());

        response.setBankName(settings.getBankName());
        response.setAccountHolderName(
                settings.getAccountHolderName()
        );
        response.setAccountNumber(settings.getAccountNumber());
        response.setIfscCode(settings.getIfscCode());
        response.setBranchName(settings.getBranchName());
        response.setUpiId(settings.getUpiId());

        response.setInvoiceNotes(settings.getInvoiceNotes());
        response.setTermsAndConditions(
                settings.getTermsAndConditions()
        );
        response.setAuthorizedPersonName(
                settings.getAuthorizedPersonName()
        );

        response.setStatus(settings.getStatus());

        response.setCreatedAt(settings.getCreatedAt());
        response.setUpdatedAt(settings.getUpdatedAt());

        return response;
    }
}
