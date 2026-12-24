
package org.example.backend.salesinvoice.service;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.example.backend.salesinvoice.entity.SalesInvoice;
import org.example.backend.salesinvoice.entity.SalesInvoiceItem;
import org.example.backend.salesinvoice.entity.SalesReturn;
import org.example.backend.salesinvoice.entity.SalesReturnItem;

import org.example.backend.salesinvoice.repo.SalesInvoiceRepository;
import org.example.backend.salesinvoice.repo.SalesInvoiceItemRepository;
import org.example.backend.salesinvoice.repo.SalesReturnRepository;
import org.example.backend.salesinvoice.repo.SalesReturnItemRepository;

import org.example.backend.salesinvoice.dto.salesreturn.SalesReturnRequest;
import org.example.backend.salesinvoice.dto.salesreturn.SalesReturnResponse;

import org.example.backend.salesinvoice.dto.salesreturnitem.SalesReturnItemRequest;
import org.example.backend.salesinvoice.dto.salesreturnitem.SalesReturnItemResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.security.SecureRandom;

import java.time.LocalDate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class SalesReturnService {

    private final SalesInvoiceRepository salesInvoiceRepository;
    private final SalesInvoiceItemRepository salesInvoiceItemRepository;
    private final SalesReturnRepository salesReturnRepository;
    private final SalesReturnItemRepository salesReturnItemRepository;

    private static final BigDecimal ZERO =
            BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    private static final SecureRandom RANDOM = new SecureRandom();


    // ==========================================
    // CREATE SALES RETURN
    // ==========================================

    public SalesReturnResponse createReturn(SalesReturnRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Return request is required");
        }

        if (request.getInvoiceNumber() == null
                || request.getInvoiceNumber().isBlank()) {
            throw new IllegalArgumentException("Invoice number is required");
        }

        if (request.getReturnDate() == null) {
            throw new IllegalArgumentException("Return date is required");
        }

        if (request.getReturnReason() == null
                || request.getReturnReason().isBlank()) {
            throw new IllegalArgumentException("Return reason is required");
        }

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one return item is required"
            );
        }


        // ==========================================
        // 1. FIND AND LOCK ORIGINAL INVOICE
        // ==========================================

        SalesInvoice invoice = salesInvoiceRepository
                .findByInvoiceNumberForUpdate(
                        request.getInvoiceNumber().trim()
                )
                .orElseThrow(() ->
                        new EntityNotFoundException("Sales invoice not found")
                );

        if ("CANCELLED".equalsIgnoreCase(invoice.getInvoiceStatus())) {
            throw new IllegalArgumentException(
                    "Cannot return items from a cancelled invoice"
            );
        }


        // ==========================================
        // 2. GET ORIGINAL INVOICE TOTAL
        // ==========================================

        // Original invoice amount must never change.

        BigDecimal originalGrandTotal = safeAmount(
                invoice.getGrandTotal()
        );

        if (originalGrandTotal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Original invoice total must be greater than zero"
            );
        }


        // ==========================================
        // 3. CALCULATE PREVIOUS RETURN AMOUNT
        // ==========================================

        BigDecimal previousReturnedAmount = salesReturnRepository
                .findBySalesInvoiceIdOrderByReturnDateDesc(invoice.getId())
                .stream()
                .filter(salesReturn ->
                        salesReturn.getReturnStatus() != null
                                && "RETURNED".equalsIgnoreCase(
                                salesReturn.getReturnStatus()
                        )
                )
                .map(salesReturn ->
                        safeAmount(salesReturn.getTotalReturnAmount())
                )
                .reduce(ZERO, BigDecimal::add);

        previousReturnedAmount = safeAmount(previousReturnedAmount);


        // ==========================================
        // 4. CALCULATE REMAINING RETURNABLE AMOUNT
        // ==========================================

        BigDecimal remainingReturnableAmount = originalGrandTotal
                .subtract(previousReturnedAmount)
                .setScale(2, RoundingMode.HALF_UP);

        if (remainingReturnableAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "This invoice has already reached its maximum return amount."
            );
        }


        // ==========================================
        // 5. CREATE RETURN HEADER
        // ==========================================

        SalesReturn salesReturn = new SalesReturn();

        salesReturn.setReturnNumber(generateReturnNumber());
        salesReturn.setSalesInvoice(invoice);
        salesReturn.setReturnDate(request.getReturnDate());
        salesReturn.setReturnReason(request.getReturnReason().trim());
        salesReturn.setReturnDescription(request.getReturnDescription());
        salesReturn.setNotes(request.getNotes());
        salesReturn.setReturnStatus("RETURNED");


        // ==========================================
        // 6. PREPARE RETURN ITEMS
        // ==========================================

        List<SalesReturnItem> returnItems = new ArrayList<>();

        BigDecimal totalReturnAmount = ZERO;

        Map<Long, BigDecimal> requestedQuantities = new HashMap<>();

        for (SalesReturnItemRequest itemRequest : request.getItems()) {

            if (itemRequest == null) {
                throw new IllegalArgumentException("Invalid return item");
            }

            if (itemRequest.getSalesInvoiceItemId() == null) {
                throw new IllegalArgumentException(
                        "Sales invoice item ID is required"
                );
            }

            BigDecimal returnQuantity = itemRequest.getReturnQuantity();

            if (returnQuantity == null
                    || returnQuantity.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Return quantity must be greater than zero"
                );
            }

            returnQuantity = returnQuantity.setScale(
                    3,
                    RoundingMode.HALF_UP
            );

            if (returnQuantity.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Return quantity must be greater than zero"
                );
            }


            // ==========================================
            // 7. FIND ITEM UNDER ORIGINAL INVOICE
            // ==========================================

            SalesInvoiceItem invoiceItem = salesInvoiceItemRepository
                    .findByIdAndSalesInvoiceId(
                            itemRequest.getSalesInvoiceItemId(),
                            invoice.getId()
                    )
                    .orElseThrow(() ->
                            new EntityNotFoundException(
                                    "Invoice item not found in this invoice"
                            )
                    );

            BigDecimal originalQuantity = invoiceItem.getQuantity();

            if (originalQuantity == null
                    || originalQuantity.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalStateException(
                        "Invalid original invoice item quantity"
                );
            }

            originalQuantity = originalQuantity.setScale(
                    3,
                    RoundingMode.HALF_UP
            );


            // ==========================================
            // 8. CHECK PREVIOUSLY RETURNED QUANTITY
            // ==========================================

            BigDecimal alreadyReturned = salesReturnItemRepository
                    .findBySalesInvoiceItemId(invoiceItem.getId())
                    .stream()
                    .filter(item -> item.getSalesReturn() != null)
                    .filter(item ->
                            "RETURNED".equalsIgnoreCase(
                                    item.getSalesReturn().getReturnStatus()
                            )
                    )
                    .map(SalesReturnItem::getReturnQuantity)
                    .filter(quantity -> quantity != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            alreadyReturned = alreadyReturned.setScale(
                    3,
                    RoundingMode.HALF_UP
            );

            BigDecimal requestedBefore = requestedQuantities
                    .getOrDefault(
                            invoiceItem.getId(),
                            BigDecimal.ZERO
                    );

            BigDecimal availableQuantity = originalQuantity
                    .subtract(alreadyReturned)
                    .subtract(requestedBefore);

            if (availableQuantity.compareTo(BigDecimal.ZERO) < 0) {
                availableQuantity = BigDecimal.ZERO;
            }

            if (returnQuantity.compareTo(availableQuantity) > 0) {
                throw new IllegalArgumentException(
                        "Return quantity exceeds available quantity for product: "
                                + invoiceItem.getProductName()
                                + ". Available quantity: "
                                + availableQuantity
                );
            }

            requestedQuantities.put(
                    invoiceItem.getId(),
                    requestedBefore.add(returnQuantity)
            );


            // ==========================================
            // 9. USE ORIGINAL INVOICE UNIT PRICE
            // ==========================================

            // Never trust the frontend-sent return price.

            BigDecimal returnUnitPrice = safeAmount(
                    invoiceItem.getUnitPrice()
            );

            if (returnUnitPrice.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalStateException(
                        "Invalid original invoice item price"
                );
            }

            // No GST and no additional discount deduction.

            BigDecimal returnAmount = returnUnitPrice
                    .multiply(returnQuantity)
                    .setScale(2, RoundingMode.HALF_UP);


            // ==========================================
            // 10. CREATE RETURN ITEM
            // ==========================================

            SalesReturnItem returnItem = new SalesReturnItem();

            returnItem.setSalesReturn(salesReturn);
            returnItem.setSalesInvoiceItem(invoiceItem);

            returnItem.setProductName(invoiceItem.getProductName());
            returnItem.setVariantName(invoiceItem.getVariantName());
            returnItem.setSku(invoiceItem.getSku());

            returnItem.setReturnQuantity(returnQuantity);

            returnItem.setUnitPrice(returnUnitPrice);
            returnItem.setReturnUnitPrice(returnUnitPrice);

            returnItem.setDiscountAmount(ZERO);

            returnItem.setTaxableAmount(returnAmount);

            // GST is zero for returns in the current return calculation.

            returnItem.setCgstAmount(ZERO);
            returnItem.setSgstAmount(ZERO);
            returnItem.setIgstAmount(ZERO);
            returnItem.setTotalTaxAmount(ZERO);

            returnItem.setReturnTotal(returnAmount);

            returnItem.setItemCondition(itemRequest.getItemCondition());
            returnItem.setNotes(itemRequest.getNotes());

            returnItems.add(returnItem);

            totalReturnAmount = totalReturnAmount.add(returnAmount);
        }


        // ==========================================
        // 11. CHECK CUMULATIVE RETURN AMOUNT
        // ==========================================

        totalReturnAmount = safeAmount(totalReturnAmount);

        if (totalReturnAmount.compareTo(remainingReturnableAmount) > 0) {
            throw new IllegalArgumentException(
                    "Return amount exceeds the remaining returnable amount. "
                            + "Original invoice total: " + originalGrandTotal
                            + ", Previous returns: " + previousReturnedAmount
                            + ", Remaining returnable amount: "
                            + remainingReturnableAmount
                            + ", New return amount: " + totalReturnAmount
            );
        }


        // ==========================================
        // 12. SET RETURN HEADER TOTALS
        // ==========================================

        salesReturn.setTotalTaxableAmount(totalReturnAmount);
        salesReturn.setTotalReturnAmount(totalReturnAmount);

        salesReturn.setCgstAmount(ZERO);
        salesReturn.setSgstAmount(ZERO);
        salesReturn.setIgstAmount(ZERO);
        salesReturn.setTotalTaxAmount(ZERO);

        salesReturn.setReturnStatus("RETURNED");


        // ==========================================
        // 13. SAVE RETURN HEADER AND ITEMS
        // ==========================================

        SalesReturn savedReturn = salesReturnRepository.save(salesReturn);

        for (SalesReturnItem item : returnItems) {
            item.setSalesReturn(savedReturn);
        }

        salesReturnItemRepository.saveAll(returnItems);


        // ==========================================
        // 14. UPDATE ORIGINAL INVOICE RETURN SUMMARY
        // ==========================================

        BigDecimal newTotalReturnedAmount = previousReturnedAmount
                .add(totalReturnAmount)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal newAdjustedGrandTotal = originalGrandTotal
                .subtract(newTotalReturnedAmount)
                .setScale(2, RoundingMode.HALF_UP);

        invoice.setTotalReturnedAmount(newTotalReturnedAmount);

        // Original grandTotal is NOT changed.

        invoice.setAdjustedGrandTotal(newAdjustedGrandTotal);


        // ==========================================
        // 15. RECALCULATE CUSTOMER BALANCE
        // ==========================================

        BigDecimal totalPaid = safeAmount(invoice.getTotalPaid());

        BigDecimal balanceDue = newAdjustedGrandTotal
                .subtract(totalPaid)
                .setScale(2, RoundingMode.HALF_UP);

        // Do not store a negative outstanding balance.
        // Excess payment needs a separate customer-credit/refund ledger.

        if (balanceDue.compareTo(BigDecimal.ZERO) < 0) {
            balanceDue = ZERO;
        }

        invoice.setBalanceDue(balanceDue);


        // ==========================================
        // 16. UPDATE PAYMENT STATUS
        // ==========================================

        if (totalPaid.compareTo(BigDecimal.ZERO) <= 0) {

            invoice.setPaymentStatus("UNPAID");

        } else if (balanceDue.compareTo(BigDecimal.ZERO) == 0) {

            invoice.setPaymentStatus("PAID");

        } else {

            invoice.setPaymentStatus("PARTIALLY_PAID");
        }

        salesInvoiceRepository.save(invoice);


        // ==========================================
        // 17. RETURN RESPONSE
        // ==========================================

        return mapToResponse(savedReturn);
    }


    // ==========================================
    // GET RETURN BY ID
    // ==========================================

    @Transactional(readOnly = true)
    public SalesReturnResponse getReturnById(Long returnId) {

        if (returnId == null) {
            throw new IllegalArgumentException("Return ID is required");
        }

        SalesReturn salesReturn = salesReturnRepository
                .findById(returnId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Sales return not found")
                );

        return mapToResponse(salesReturn);
    }


    // ==========================================
    // GET ALL RETURNS
    // ==========================================

    @Transactional(readOnly = true)
    public List<SalesReturnResponse> getAllReturns() {

        return salesReturnRepository
                .findAllByOrderByReturnDateDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    // ==========================================
    // GET RETURNS BY INVOICE ID
    // ==========================================

    @Transactional(readOnly = true)
    public List<SalesReturnResponse> getReturnsByInvoiceId(Long invoiceId) {

        if (invoiceId == null) {
            throw new IllegalArgumentException("Invoice ID is required");
        }

        salesInvoiceRepository.findById(invoiceId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Sales invoice not found")
                );

        return salesReturnRepository
                .findBySalesInvoiceIdOrderByReturnDateDesc(invoiceId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    // ==========================================
    // GENERATE RETURN NUMBER
    // ==========================================

    private String generateReturnNumber() {

        for (int attempt = 0; attempt < 100; attempt++) {

            String returnNumber = "RET-"
                    + LocalDate.now().getYear()
                    + "-"
                    + (100000 + RANDOM.nextInt(900000));

            if (!salesReturnRepository.existsByReturnNumber(returnNumber)) {
                return returnNumber;
            }
        }

        throw new IllegalStateException(
                "Unable to generate a unique return number"
        );
    }


    // ==========================================
    // SAFE BIG DECIMAL
    // ==========================================

    private BigDecimal safeAmount(BigDecimal amount) {

        if (amount == null) {
            return ZERO;
        }

        return amount.setScale(2, RoundingMode.HALF_UP);
    }


    // ==========================================
    // MAP RETURN ENTITY TO RESPONSE
    // ==========================================

    private SalesReturnResponse mapToResponse(SalesReturn salesReturn) {

        SalesReturnResponse response = new SalesReturnResponse();

        response.setId(salesReturn.getId());
        response.setReturnNumber(salesReturn.getReturnNumber());
        response.setReturnDate(salesReturn.getReturnDate());
        response.setReturnStatus(salesReturn.getReturnStatus());

        SalesInvoice invoice = salesReturn.getSalesInvoice();

        response.setSalesInvoiceId(invoice.getId());
        response.setInvoiceNumber(invoice.getInvoiceNumber());
        response.setInvoiceDate(invoice.getInvoiceDate());
        response.setCustomerName(invoice.getCustomerName());

        response.setReturnReason(salesReturn.getReturnReason());
        response.setReturnDescription(salesReturn.getReturnDescription());
        response.setNotes(salesReturn.getNotes());

        response.setTotalTaxableAmount(
                salesReturn.getTotalTaxableAmount()
        );

        response.setCgstAmount(ZERO);
        response.setSgstAmount(ZERO);
        response.setIgstAmount(ZERO);
        response.setTotalTaxAmount(ZERO);

        response.setTotalReturnAmount(
                salesReturn.getTotalReturnAmount()
        );

        List<SalesReturnItemResponse> itemResponses =
                salesReturnItemRepository
                        .findBySalesReturnIdOrderByIdAsc(salesReturn.getId())
                        .stream()
                        .map(this::mapItemToResponse)
                        .toList();

        response.setItems(itemResponses);

        response.setCreatedAt(salesReturn.getCreatedAt());
        response.setUpdatedAt(salesReturn.getUpdatedAt());

        return response;
    }


    // ==========================================
    // MAP RETURN ITEM
    // ==========================================

    private SalesReturnItemResponse mapItemToResponse(
            SalesReturnItem item
    ) {

        SalesReturnItemResponse response =
                new SalesReturnItemResponse();

        response.setId(item.getId());

        response.setSalesInvoiceItemId(
                item.getSalesInvoiceItem().getId()
        );

        response.setProductId(
                item.getSalesInvoiceItem().getProduct() != null
                        ? item.getSalesInvoiceItem().getProduct().getId()
                        : null
        );

        response.setProductName(item.getProductName());
        response.setVariantName(item.getVariantName());
        response.setSku(item.getSku());

        response.setReturnQuantity(item.getReturnQuantity());

        response.setUnitPrice(item.getUnitPrice());
        response.setReturnUnitPrice(item.getReturnUnitPrice());

        response.setDiscountAmount(item.getDiscountAmount());
        response.setTaxableAmount(item.getTaxableAmount());

        response.setCgstAmount(ZERO);
        response.setSgstAmount(ZERO);
        response.setIgstAmount(ZERO);
        response.setTotalTaxAmount(ZERO);

        response.setReturnTotal(item.getReturnTotal());

        response.setItemCondition(item.getItemCondition());
        response.setNotes(item.getNotes());

        return response;
    }
}
