 package org.example.backend.supplier.service;

import org.example.backend.supplier.entity.Supplier;
import org.example.backend.supplier.entity.SupplierStatus;
import org.example.backend.supplier.repo.SupplierRepository;
import org.example.backend.supplier.dto.Supplier.SupplierRequest;
import org.example.backend.supplier.dto.Supplier.SupplierResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class SupplierService {

    private final SupplierRepository supplierRepository;


    // CREATE SUPPLIER
    public SupplierResponse createSupplier(SupplierRequest request) {

        String gstNumber = normalizeGst(request.getGstNumber());

        if (gstNumber != null &&
                supplierRepository.existsByGstNumber(gstNumber)) {
            throw new RuntimeException("GST number already exists");
        }

        Supplier supplier = new Supplier();

        supplier.setSupplierName(request.getSupplierName().trim());
        supplier.setContactPerson(request.getContactPerson());
        supplier.setPhoneNumber(request.getPhoneNumber().trim());
        supplier.setAlternatePhoneNumber(request.getAlternatePhoneNumber());
        supplier.setEmail(request.getEmail());
        supplier.setAddress(request.getAddress());
        supplier.setCity(request.getCity());
        supplier.setDistrict(request.getDistrict());
        supplier.setState(request.getState());
        supplier.setPincode(request.getPincode());
        supplier.setGstNumber(gstNumber);
        supplier.setStatus(SupplierStatus.ACTIVE);

        Supplier savedSupplier = supplierRepository.save(supplier);

        return mapToResponse(savedSupplier);
    }


    // GET ALL SUPPLIERS WITH PAGINATION
    // Includes ACTIVE + INACTIVE
    @Transactional(readOnly = true)
    public Page<SupplierResponse> getAllSuppliers(Pageable pageable) {

        return supplierRepository.findAll(pageable)
                .map(this::mapToResponse);
    }


    // GET SUPPLIER BY ID
    @Transactional(readOnly = true)
    public SupplierResponse getSupplierById(Long id) {

        return mapToResponse(getSupplier(id));
    }


    // UPDATE SUPPLIER
    public SupplierResponse updateSupplier(
            Long id,
            SupplierRequest request
    ) {

        Supplier supplier = getSupplier(id);

        String gstNumber = normalizeGst(request.getGstNumber());

        if (gstNumber != null &&
                supplierRepository.existsByGstNumberAndIdNot(gstNumber, id)) {
            throw new RuntimeException("GST number already exists");
        }

        supplier.setSupplierName(request.getSupplierName().trim());
        supplier.setContactPerson(request.getContactPerson());
        supplier.setPhoneNumber(request.getPhoneNumber().trim());
        supplier.setAlternatePhoneNumber(request.getAlternatePhoneNumber());
        supplier.setEmail(request.getEmail());
        supplier.setAddress(request.getAddress());
        supplier.setCity(request.getCity());
        supplier.setDistrict(request.getDistrict());
        supplier.setState(request.getState());
        supplier.setPincode(request.getPincode());
        supplier.setGstNumber(gstNumber);

        Supplier updatedSupplier = supplierRepository.save(supplier);

        return mapToResponse(updatedSupplier);
    }


    // TOGGLE SUPPLIER STATUS
    public SupplierResponse toggleSupplierStatus(Long id) {

        Supplier supplier = getSupplier(id);

        if (supplier.getStatus() == SupplierStatus.ACTIVE) {
            supplier.setStatus(SupplierStatus.INACTIVE);
        } else {
            supplier.setStatus(SupplierStatus.ACTIVE);
        }

        Supplier updatedSupplier = supplierRepository.save(supplier);

        return mapToResponse(updatedSupplier);
    }


    // SEARCH ACTIVE SUPPLIERS WITH PAGINATION
    @Transactional(readOnly = true)
    public Page<SupplierResponse> searchSuppliers(
            String keyword,
            Pageable pageable
    ) {

        if (keyword == null || keyword.trim().isEmpty()) {
            throw new RuntimeException("Search keyword is required");
        }

        return supplierRepository
                .findByStatusAndSupplierNameContainingIgnoreCaseOrStatusAndPhoneNumberContaining(
                        SupplierStatus.ACTIVE,
                        keyword.trim(),
                        SupplierStatus.ACTIVE,
                        keyword.trim(),
                        pageable
                )
                .map(this::mapToResponse);
    }


    // FIND SUPPLIER BY ID
    private Supplier getSupplier(Long id) {

        return supplierRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Supplier not found with ID: " + id
                        ));
    }


    // ENTITY TO RESPONSE DTO
    private SupplierResponse mapToResponse(Supplier supplier) {

        SupplierResponse response = new SupplierResponse();

        response.setId(supplier.getId());
        response.setSupplierName(supplier.getSupplierName());
        response.setContactPerson(supplier.getContactPerson());
        response.setPhoneNumber(supplier.getPhoneNumber());
        response.setAlternatePhoneNumber(supplier.getAlternatePhoneNumber());
        response.setEmail(supplier.getEmail());
        response.setAddress(supplier.getAddress());
        response.setCity(supplier.getCity());
        response.setDistrict(supplier.getDistrict());
        response.setState(supplier.getState());
        response.setPincode(supplier.getPincode());
        response.setGstNumber(supplier.getGstNumber());
        response.setStatus(supplier.getStatus());
        response.setCreatedAt(supplier.getCreatedAt());
        response.setUpdatedAt(supplier.getUpdatedAt());

        return response;
    }


    // NORMALIZE GST NUMBER
    private String normalizeGst(String gstNumber) {

        if (gstNumber == null || gstNumber.isBlank()) {
            return null;
        }

        return gstNumber.trim().toUpperCase(Locale.ROOT);
    }
}
