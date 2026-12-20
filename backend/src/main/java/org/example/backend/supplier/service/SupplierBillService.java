
package org.example.backend.supplier.service;

import lombok.RequiredArgsConstructor;

import org.example.backend.supplier.dto.SupplierBill.SupplierBillRequest;
import org.example.backend.supplier.dto.SupplierBill.SupplierBillResponse;
import org.example.backend.supplier.entity.Supplier;
import org.example.backend.supplier.entity.SupplierBill;
import org.example.backend.supplier.entity.SupplierStatus;

import org.example.backend.supplier.repo.SupplierRepository;
import org.example.backend.supplier.repo.SupplierBillRepository;



import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SupplierBillService {

    private final SupplierBillRepository supplierBillRepository;
    private final SupplierRepository supplierRepository;

    // CREATE SUPPLIER BILL
    public SupplierBillResponse createSupplierBill(
            SupplierBillRequest request) {

        Supplier supplier = getActiveSupplier(request.getSupplierId());

        // Check duplicate invoice number for this supplier
        boolean exists =
                supplierBillRepository
                        .existsBySupplierIdAndSupplierInvoiceNumber(
                                request.getSupplierId(),
                                request.getSupplierInvoiceNumber().trim()
                        );

        if (exists) {
            throw new RuntimeException(
                    "This invoice number already exists for this supplier"
            );
        }

        SupplierBill bill = new SupplierBill();

        bill.setSupplier(supplier);
        bill.setSupplierInvoiceNumber(
                request.getSupplierInvoiceNumber().trim()
        );
        bill.setPurchaseDate(request.getPurchaseDate());
        bill.setTotalAmount(request.getTotalAmount());

        SupplierBill savedBill =
                supplierBillRepository.save(bill);

        return mapToResponse(savedBill);
    }

    // GET ALL SUPPLIER BILLS
    @Transactional(readOnly = true)
    public List<SupplierBillResponse> getAllSupplierBills() {

        return supplierBillRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET BILL BY ID
    @Transactional(readOnly = true)
    public SupplierBillResponse getSupplierBillById(Long id) {

        SupplierBill bill = getBill(id);

        return mapToResponse(bill);
    }

    // GET BILLS BY SUPPLIER
    @Transactional(readOnly = true)
    public List<SupplierBillResponse> getBillsBySupplier(Long supplierId) {

        return supplierBillRepository.findBySupplierId(supplierId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // UPDATE SUPPLIER BILL
    public SupplierBillResponse updateSupplierBill(
            Long id,
            SupplierBillRequest request) {

        SupplierBill bill = getBill(id);

        Supplier supplier = getActiveSupplier(request.getSupplierId());

        boolean duplicate =
                supplierBillRepository
                        .existsBySupplierIdAndSupplierInvoiceNumber(
                                request.getSupplierId(),
                                request.getSupplierInvoiceNumber().trim()
                        );

        // Allow the existing bill to retain its own invoice number
        if (duplicate &&
                (!bill.getSupplier().getId().equals(request.getSupplierId())
                        || !bill.getSupplierInvoiceNumber().equalsIgnoreCase(
                        request.getSupplierInvoiceNumber().trim()))) {

            throw new RuntimeException(
                    "This invoice number already exists for this supplier"
            );
        }

        bill.setSupplier(supplier);
        bill.setSupplierInvoiceNumber(
                request.getSupplierInvoiceNumber().trim()
        );
        bill.setPurchaseDate(request.getPurchaseDate());
        bill.setTotalAmount(request.getTotalAmount());

        SupplierBill updatedBill =
                supplierBillRepository.save(bill);

        return mapToResponse(updatedBill);
    }

    // DELETE SUPPLIER BILL
    public void deleteSupplierBill(Long id) {

        SupplierBill bill = getBill(id);

        supplierBillRepository.delete(bill);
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
        response.setBillImageUrl(bill.getBillImageUrl());
        response.setBillImagePublicId(bill.getBillImagePublicId());
        response.setCreatedAt(bill.getCreatedAt());
        response.setUpdatedAt(bill.getUpdatedAt());

        return response;
    }
}
