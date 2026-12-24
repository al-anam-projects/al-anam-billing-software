
package org.example.backend.supplier.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import lombok.RequiredArgsConstructor;

import org.example.backend.supplier.dto.SupplierBill.SupplierBillRequest;
import org.example.backend.supplier.dto.SupplierBill.SupplierBillUpdateRequest;
import org.example.backend.supplier.dto.SupplierBill.SupplierBillResponse;

import org.example.backend.supplier.entity.Supplier;
import org.example.backend.supplier.entity.SupplierBill;
import org.example.backend.supplier.entity.SupplierStatus;

import org.example.backend.supplier.repo.SupplierRepository;
import org.example.backend.supplier.repo.SupplierBillRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class SupplierBillService {

    private final SupplierBillRepository supplierBillRepository;
    private final SupplierRepository supplierRepository;
    private final Cloudinary cloudinary;


    // CREATE SUPPLIER BILL
    public SupplierBillResponse createSupplierBill(
            SupplierBillRequest request) {

        Supplier supplier = getActiveSupplier(request.getSupplierId());

        String invoiceNumber =
                request.getSupplierInvoiceNumber().trim();

        boolean exists =
                supplierBillRepository
                        .existsBySupplierIdAndSupplierInvoiceNumber(
                                request.getSupplierId(),
                                invoiceNumber
                        );

        if (exists) {
            throw new RuntimeException(
                    "This invoice number already exists for this supplier"
            );
        }

        validatePaymentDate(
                request.getPurchaseDate(),
                request.getPaymentDate()
        );

        SupplierBill bill = new SupplierBill();

        bill.setSupplier(supplier);
        bill.setSupplierInvoiceNumber(invoiceNumber);
        bill.setPurchaseDate(request.getPurchaseDate());
        bill.setTotalAmount(request.getTotalAmount());

        // Payment details
        bill.setPaymentDate(request.getPaymentDate());
        bill.setTransactionType(request.getTransactionType());
        bill.setTransactionReference(request.getTransactionReference());

        // Upload invoice if provided
        if (request.getBillFile() != null &&
                !request.getBillFile().isEmpty()) {

            Map<String, Object> uploadResult =
                    uploadToCloudinary(request.getBillFile());

            bill.setBillImageUrl(
                    (String) uploadResult.get("secure_url")
            );

            bill.setBillImagePublicId(
                    (String) uploadResult.get("public_id")
            );
        }

        SupplierBill savedBill =
                supplierBillRepository.save(bill);

        return mapToResponse(savedBill);
    }


    // GET ALL SUPPLIER BILLS WITH PAGINATION
    @Transactional(readOnly = true)
    public Page<SupplierBillResponse> getAllSupplierBills(
            Pageable pageable) {

        return supplierBillRepository.findAll(pageable)
                .map(this::mapToResponse);
    }


    // GET BILL BY ID
    @Transactional(readOnly = true)
    public SupplierBillResponse getSupplierBillById(Long id) {

        return mapToResponse(getBill(id));
    }


    // GET BILLS BY SUPPLIER WITH PAGINATION
    @Transactional(readOnly = true)
    public Page<SupplierBillResponse> getBillsBySupplier(
            Long supplierId,
            Pageable pageable) {

        return supplierBillRepository
                .findBySupplierId(supplierId, pageable)
                .map(this::mapToResponse);
    }


    // SEARCH SUPPLIER BILLS BY INVOICE NUMBER WITH PAGINATION
    @Transactional(readOnly = true)
    public Page<SupplierBillResponse> searchSupplierBills(
            String invoiceNumber,
            Pageable pageable) {

        if (invoiceNumber == null || invoiceNumber.isBlank()) {
            throw new RuntimeException(
                    "Invoice number is required"
            );
        }

        return supplierBillRepository
                .findBySupplierInvoiceNumberContainingIgnoreCase(
                        invoiceNumber.trim(),
                        pageable
                )
                .map(this::mapToResponse);
    }


    // UPDATE SUPPLIER BILL DETAILS ONLY
    // Existing image remains unchanged
    public SupplierBillResponse updateSupplierBill(
            Long id,
            SupplierBillUpdateRequest request) {

        SupplierBill bill = getBill(id);

        Supplier supplier =
                getActiveSupplier(request.getSupplierId());

        String invoiceNumber =
                request.getSupplierInvoiceNumber().trim();

        boolean duplicate =
                supplierBillRepository
                        .existsBySupplierIdAndSupplierInvoiceNumber(
                                request.getSupplierId(),
                                invoiceNumber
                        );

        boolean sameExistingInvoice =
                bill.getSupplier().getId().equals(request.getSupplierId())
                        && bill.getSupplierInvoiceNumber()
                        .equalsIgnoreCase(invoiceNumber);

        if (duplicate && !sameExistingInvoice) {
            throw new RuntimeException(
                    "This invoice number already exists for this supplier"
            );
        }

        validatePaymentDate(
                request.getPurchaseDate(),
                request.getPaymentDate()
        );

        bill.setSupplier(supplier);
        bill.setSupplierInvoiceNumber(invoiceNumber);
        bill.setPurchaseDate(request.getPurchaseDate());
        bill.setTotalAmount(request.getTotalAmount());

        // Update payment details
        bill.setPaymentDate(request.getPaymentDate());
        bill.setTransactionType(request.getTransactionType());
        bill.setTransactionReference(request.getTransactionReference());

        SupplierBill updatedBill =
                supplierBillRepository.save(bill);

        return mapToResponse(updatedBill);
    }


    // UPLOAD OR REPLACE SUPPLIER BILL IMAGE / PDF
    public SupplierBillResponse updateSupplierBillImage(
            Long id,
            MultipartFile billFile) {

        SupplierBill bill = getBill(id);

        if (billFile == null || billFile.isEmpty()) {
            throw new RuntimeException(
                    "Please select an image or PDF file"
            );
        }

        // Upload new file first
        Map<String, Object> uploadResult =
                uploadToCloudinary(billFile);

        String newUrl =
                (String) uploadResult.get("secure_url");

        String newPublicId =
                (String) uploadResult.get("public_id");

        String oldPublicId =
                bill.getBillImagePublicId();

        // Update bill with new file details
        bill.setBillImageUrl(newUrl);
        bill.setBillImagePublicId(newPublicId);

        SupplierBill updatedBill =
                supplierBillRepository.save(bill);

        // Delete old file after saving new file
        if (oldPublicId != null && !oldPublicId.isBlank()) {
            deleteFromCloudinary(oldPublicId);
        }

        return mapToResponse(updatedBill);
    }


    // DELETE ENTIRE SUPPLIER BILL
    public void deleteSupplierBill(Long id) {

        SupplierBill bill = getBill(id);

        String publicId =
                bill.getBillImagePublicId();

        // Delete database record
        supplierBillRepository.delete(bill);

        // Delete associated Cloudinary file
        if (publicId != null && !publicId.isBlank()) {
            deleteFromCloudinary(publicId);
        }
    }


    // UPLOAD FILE TO CLOUDINARY
    private Map<String, Object> uploadToCloudinary(
            MultipartFile file) {

        try {

            validateFile(file);

            return cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "alanam-vylux/supplier-bills",
                            "resource_type", "auto"
                    )
            );

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to upload supplier invoice",
                    e
            );
        }
    }


    // DELETE FILE FROM CLOUDINARY
    private void deleteFromCloudinary(String publicId) {

        try {

            cloudinary.uploader().destroy(
                    publicId,
                    ObjectUtils.asMap(
                            "resource_type", "image"
                    )
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to delete supplier invoice from Cloudinary",
                    e
            );
        }
    }


    // VALIDATE FILE
    private void validateFile(MultipartFile file) {

        String contentType = file.getContentType();

        if (contentType == null ||
                !(contentType.equalsIgnoreCase("image/jpeg")
                        || contentType.equalsIgnoreCase("image/png")
                        || contentType.equalsIgnoreCase("image/webp")
                        || contentType.equalsIgnoreCase("application/pdf"))) {

            throw new RuntimeException(
                    "Only JPG, PNG, WEBP and PDF files are allowed"
            );
        }

        // Maximum 10 MB
        if (file.getSize() > 10 * 1024 * 1024) {

            throw new RuntimeException(
                    "File size cannot exceed 10 MB"
            );
        }
    }


    // VALIDATE PAYMENT DATE
    private void validatePaymentDate(
            LocalDate purchaseDate,
            LocalDate paymentDate) {

        if (paymentDate.isBefore(purchaseDate)) {
            throw new RuntimeException(
                    "Payment date cannot be before purchase date"
            );
        }
    }


    // FIND BILL
    private SupplierBill getBill(Long id) {

        return supplierBillRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Supplier bill not found with ID: " + id
                        )
                );
    }


    // FIND ACTIVE SUPPLIER
    private Supplier getActiveSupplier(Long supplierId) {

        Supplier supplier = supplierRepository.findById(supplierId)
                .orElseThrow(() ->
                        new RuntimeException("Supplier not found")
                );

        if (supplier.getStatus() != SupplierStatus.ACTIVE) {
            throw new RuntimeException("Supplier is inactive");
        }

        return supplier;
    }


    // MAP ENTITY TO RESPONSE DTO
    private SupplierBillResponse mapToResponse(SupplierBill bill) {

        SupplierBillResponse response = new SupplierBillResponse();

        response.setId(bill.getId());
        response.setSupplierId(bill.getSupplier().getId());
        response.setSupplierName(bill.getSupplier().getSupplierName());

        response.setSupplierInvoiceNumber(
                bill.getSupplierInvoiceNumber()
        );

        response.setPurchaseDate(bill.getPurchaseDate());
        response.setTotalAmount(bill.getTotalAmount());

        // Payment details
        response.setPaymentDate(bill.getPaymentDate());
        response.setTransactionType(bill.getTransactionType());
        response.setTransactionReference(bill.getTransactionReference());

        // Invoice attachment
        response.setBillImageUrl(bill.getBillImageUrl());

        response.setCreatedAt(bill.getCreatedAt());
        response.setUpdatedAt(bill.getUpdatedAt());

        // Do not expose Cloudinary public ID

        return response;
    }
}
