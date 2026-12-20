
package org.example.backend.supplier.service;

import lombok.RequiredArgsConstructor;

import org.example.backend.supplier.dto.SupllierBillItem.SupplierBillItemRequest;
import org.example.backend.supplier.dto.SupllierBillItem.SupplierBillItemResponse;

import org.example.backend.supplier.entity.SupplierBill;
import org.example.backend.supplier.entity.SupplierBillItem;

import org.example.backend.supplier.repo.SupplierBillItemRepository;
import org.example.backend.supplier.repo.SupplierBillRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SupplierBillItemService {

    private final SupplierBillItemRepository supplierBillItemRepository;
    private final SupplierBillRepository supplierBillRepository;


    // ADD ITEM
    public SupplierBillItemResponse addSupplierBillItem(
            Long billId,
            SupplierBillItemRequest request) {

        SupplierBill bill = getSupplierBill(billId);

        SupplierBillItem item = new SupplierBillItem();

        item.setSupplierBill(bill);
        item.setSupplierProductName(
                request.getSupplierProductName().trim()
        );

        item.setQuantity(request.getQuantity());
        item.setUnitPrice(request.getUnitPrice());
        item.setGstPercentage(request.getGstPercentage());

        calculateItemTotal(item);

        SupplierBillItem savedItem =
                supplierBillItemRepository.save(item);

        updateBillTotal(bill);

        return mapToResponse(savedItem);
    }


    // GET ALL ITEMS BY BILL ID
    @Transactional(readOnly = true)
    public List<SupplierBillItemResponse> getItemsByBillId(
            Long billId) {

        getSupplierBill(billId);

        return supplierBillItemRepository
                .findBySupplierBillId(billId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    // GET ITEM BY ID
    @Transactional(readOnly = true)
    public SupplierBillItemResponse getSupplierBillItemById(
            Long itemId) {

        return mapToResponse(getItem(itemId));
    }


    // UPDATE ITEM
    public SupplierBillItemResponse updateSupplierBillItem(
            Long itemId,
            SupplierBillItemRequest request) {

        SupplierBillItem item = getItem(itemId);

        item.setSupplierProductName(
                request.getSupplierProductName().trim()
        );

        item.setQuantity(request.getQuantity());
        item.setUnitPrice(request.getUnitPrice());
        item.setGstPercentage(request.getGstPercentage());

        calculateItemTotal(item);

        SupplierBillItem updatedItem =
                supplierBillItemRepository.save(item);

        updateBillTotal(item.getSupplierBill());

        return mapToResponse(updatedItem);
    }


    // DELETE ITEM
    public void deleteSupplierBillItem(Long itemId) {

        SupplierBillItem item = getItem(itemId);

        SupplierBill bill = item.getSupplierBill();

        supplierBillItemRepository.delete(item);

        updateBillTotal(bill);
    }


    // CALCULATE ITEM TOTAL
    private void calculateItemTotal(SupplierBillItem item) {

        BigDecimal quantity = item.getQuantity();

        BigDecimal unitPrice = item.getUnitPrice();

        BigDecimal gstPercentage =
                item.getGstPercentage() != null
                        ? item.getGstPercentage()
                        : BigDecimal.ZERO;

        BigDecimal subtotal = quantity.multiply(unitPrice);

        BigDecimal gstAmount = subtotal
                .multiply(gstPercentage)
                .divide(
                        new BigDecimal("100"),
                        2,
                        RoundingMode.HALF_UP
                );

        item.setGstPercentage(gstPercentage);
        item.setGstAmount(gstAmount);
        item.setTotalAmount(subtotal.add(gstAmount));
    }


    private void updateBillTotal(SupplierBill bill) {

        // Get all items
        List<SupplierBillItem> items =
                supplierBillItemRepository
                        .findBySupplierBillId(bill.getId());

        // Start total at zero
        BigDecimal total = BigDecimal.ZERO;

        // Loop through each item
        for (SupplierBillItem item : items) {

            total = total.add(item.getTotalAmount());
        }

        // Update bill total
        bill.setTotalAmount(total);

        // Save bill
        supplierBillRepository.save(bill);
    }


    // FIND SUPPLIER BILL
    private SupplierBill getSupplierBill(Long billId) {

        return supplierBillRepository.findById(billId)
                .orElseThrow(() ->
                        new RuntimeException("Supplier bill not found")
                );
    }


    // FIND ITEM
    private SupplierBillItem getItem(Long itemId) {

        return supplierBillItemRepository.findById(itemId)
                .orElseThrow(() ->
                        new RuntimeException("Supplier bill item not found")
                );
    }


    // MAP RESPONSE
    private SupplierBillItemResponse mapToResponse(
            SupplierBillItem item) {

        SupplierBillItemResponse response =
                new SupplierBillItemResponse();

        response.setId(item.getId());

        response.setSupplierBillId(
                item.getSupplierBill().getId()
        );

        response.setSupplierProductName(
                item.getSupplierProductName()
        );

        response.setQuantity(item.getQuantity());
        response.setUnitPrice(item.getUnitPrice());
        response.setGstPercentage(item.getGstPercentage());
        response.setGstAmount(item.getGstAmount());
        response.setTotalAmount(item.getTotalAmount());

        response.setCreatedAt(item.getCreatedAt());
        response.setUpdatedAt(item.getUpdatedAt());

        return response;
    }
}
