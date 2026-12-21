
package org.example.backend.bussinessSetings.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import lombok.RequiredArgsConstructor;


import org.example.backend.bussinessSetings.dto.BusinessSettingsRequest;
import org.example.backend.bussinessSetings.dto.BusinessSettingsResponse;
import org.example.backend.bussinessSetings.entity.BusinessSettings;
import org.example.backend.bussinessSetings.repo.BusinessSettingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BusinessSettingsService {

    private final BusinessSettingsRepository repository;
    private final Cloudinary cloudinary;


    // CREATE BUSINESS SETTINGS

    @Transactional
    public BusinessSettingsResponse createBusinessSettings(
            BusinessSettingsRequest request) {

        if (repository.existsByStatusTrue()) {
            throw new RuntimeException(
                    "An active business settings profile already exists"
            );
        }

        BusinessSettings settings = new BusinessSettings();

        mapRequestToEntity(request, settings);

        settings.setStatus(true);

        BusinessSettings saved = repository.save(settings);

        return mapToResponse(saved);
    }


    // GET ALL BUSINESS SETTINGS

    public List<BusinessSettingsResponse> getAllBusinessSettings() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    // GET ACTIVE BUSINESS SETTINGS

    public BusinessSettingsResponse getActiveBusinessSettings() {

        BusinessSettings settings = repository.findFirstByStatusTrue()
                .orElseThrow(() -> new RuntimeException(
                        "Active business settings not found"
                ));

        return mapToResponse(settings);
    }


    // GET BUSINESS SETTINGS BY ID

    public BusinessSettingsResponse getBusinessSettingsById(Long id) {

        BusinessSettings settings = getSettingsById(id);

        return mapToResponse(settings);
    }


    // UPDATE BUSINESS SETTINGS

    @Transactional
    public BusinessSettingsResponse updateBusinessSettings(
            Long id,
            BusinessSettingsRequest request) {

        BusinessSettings settings = getSettingsById(id);

        mapRequestToEntity(request, settings);

        BusinessSettings updated = repository.save(settings);

        return mapToResponse(updated);
    }


    // UPLOAD BUSINESS LOGO TO CLOUDINARY

    @Transactional
    public BusinessSettingsResponse uploadBusinessLogo(
            Long id,
            MultipartFile file) {

        BusinessSettings settings = getSettingsById(id);

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Please select a logo image");
        }

        String contentType = file.getContentType();

        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("Only image files are allowed");
        }

        try {

            // Upload new logo

            Map<?, ?> uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "alanam-vylux/business-logos",
                            "resource_type", "image"
                    )
            );

            String newLogoUrl =
                    uploadResult.get("secure_url").toString();

            String newPublicId =
                    uploadResult.get("public_id").toString();


            // Keep old public ID temporarily

            String oldPublicId = settings.getLogoPublicId();


            // Save new logo details

            settings.setLogoUrl(newLogoUrl);
            settings.setLogoPublicId(newPublicId);

            BusinessSettings updated = repository.save(settings);


            // Delete old logo after successful upload and save

            if (oldPublicId != null && !oldPublicId.isBlank()) {

                cloudinary.uploader().destroy(
                        oldPublicId,
                        ObjectUtils.asMap("resource_type", "image")
                );
            }

            return mapToResponse(updated);

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to upload business logo: " + e.getMessage()
            );
        }
    }


    // DELETE BUSINESS LOGO

    @Transactional
    public BusinessSettingsResponse deleteBusinessLogo(Long id) {

        BusinessSettings settings = getSettingsById(id);

        String publicId = settings.getLogoPublicId();

        if (publicId != null && !publicId.isBlank()) {

            try {

                cloudinary.uploader().destroy(
                        publicId,
                        ObjectUtils.asMap("resource_type", "image")
                );

            } catch (Exception e) {

                throw new RuntimeException(
                        "Failed to delete business logo: " + e.getMessage()
                );
            }
        }

        settings.setLogoUrl(null);
        settings.setLogoPublicId(null);

        BusinessSettings updated = repository.save(settings);

        return mapToResponse(updated);
    }


    // GET ENTITY BY ID

    private BusinessSettings getSettingsById(Long id) {

        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Business settings not found with ID: " + id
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
        settings.setAlternatePhoneNumber(request.getAlternatePhoneNumber());
        settings.setEmail(request.getEmail());

        settings.setGstNumber(request.getGstNumber());
        settings.setGstRegistrationType(request.getGstRegistrationType());

        settings.setBankName(request.getBankName());
        settings.setAccountHolderName(request.getAccountHolderName());
        settings.setAccountNumber(request.getAccountNumber());
        settings.setIfscCode(request.getIfscCode());
        settings.setBranchName(request.getBranchName());
        settings.setUpiId(request.getUpiId());

        settings.setInvoiceNotes(request.getInvoiceNotes());
        settings.setTermsAndConditions(request.getTermsAndConditions());
        settings.setAuthorizedPersonName(request.getAuthorizedPersonName());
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
        response.setAccountHolderName(settings.getAccountHolderName());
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
