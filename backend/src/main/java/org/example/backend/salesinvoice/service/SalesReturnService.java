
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
import java.util.List;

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

        // 1. FETCH ORIGINAL INVOICE

        SalesInvoice invoice = salesInvoiceRepository
                .findByInvoiceNumber(request.getInvoiceNumber())
                .orElseThrow(() ->
                        new EntityNotFoundException("Sales invoice not found")
                );

        if ("CANCELLED".equalsIgnoreCase(invoice.getInvoiceStatus())) {
            throw new IllegalArgumentException(
                    "Cannot return items from a cancelled invoice"
            );
        }

        // 2. CREATE RETURN ENTITY

        SalesReturn salesReturn = new SalesReturn();

        salesReturn.setReturnNumber(generateReturnNumber());
        salesReturn.setSalesInvoice(invoice);
        salesReturn.setReturnDate(LocalDate.now());

        salesReturn.setReturnReason(request.getReturnReason());

        salesReturn.setReturnDescription(
                request.getReturnDescription()
        );

        salesReturn.setRefundMethod(request.getRefundMethod());

        salesReturn.setRefundReference(request.getRefundReference());

        salesReturn.setNotes(request.getNotes());


        // 3. CALCULATE RETURN ITEMS

        List<SalesReturnItem> returnItems = new ArrayList<>();

        BigDecimal totalTaxableAmount = ZERO;

        for (SalesReturnItemRequest itemRequest : request.getItems()) {

            if (itemRequest.getReturnQuantity() == null
                    || itemRequest.getReturnQuantity()
                    .compareTo(BigDecimal.ZERO) <= 0) {

                throw new IllegalArgumentException(
                        "Return quantity must be greater than zero"
                );
            }

            // FIND ORIGINAL INVOICE ITEM

            SalesInvoiceItem invoiceItem =
                    salesInvoiceItemRepository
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

            // CHECK PREVIOUSLY RETURNED QUANTITY

            BigDecimal alreadyReturned = salesReturnItemRepository
                    .findBySalesInvoiceItemId(invoiceItem.getId())
                    .stream()
                    .filter(item ->
                            item.getSalesReturn() != null
                                    && !"CANCELLED".equalsIgnoreCase(
                                    item.getSalesReturn().getReturnStatus()
                            )
                    )
                    .map(SalesReturnItem::getReturnQuantity)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal availableQuantity = originalQuantity
                    .subtract(alreadyReturned);

            BigDecimal returnQuantity = itemRequest.getReturnQuantity();

            if (returnQuantity.compareTo(availableQuantity) > 0) {
                throw new IllegalArgumentException(
                        "Return quantity exceeds available quantity for product: "
                                + invoiceItem.getProductName()
                                + ". Available quantity: "
                                + availableQuantity
                );
            }

            // CALCULATE ORIGINAL NET UNIT PRICE AFTER DISCOUNT

            BigDecimal originalTaxableAmount =
                    invoiceItem.getTaxableAmount();

            BigDecimal netUnitPrice = originalTaxableAmount
                    .divide(originalQuantity, 8, RoundingMode.HALF_UP);

            // CALCULATE RETURN TAXABLE AMOUNT

            BigDecimal returnTaxableAmount = netUnitPrice
                    .multiply(returnQuantity)
                    .setScale(2, RoundingMode.HALF_UP);

            // CALCULATE RETURN DISCOUNT

            BigDecimal originalDiscount =
                    invoiceItem.getDiscountAmount() != null
                            ? invoiceItem.getDiscountAmount()
                            : ZERO;

            BigDecimal originalDiscountPerUnit = originalDiscount
                    .divide(originalQuantity, 8, RoundingMode.HALF_UP);

            BigDecimal returnDiscount = originalDiscountPerUnit
                    .multiply(returnQuantity)
                    .setScale(2, RoundingMode.HALF_UP);

            // CREATE RETURN ITEM

            SalesReturnItem returnItem = new SalesReturnItem();

            returnItem.setSalesReturn(salesReturn);

            returnItem.setSalesInvoiceItem(invoiceItem);

            returnItem.setProductName(invoiceItem.getProductName());

            returnItem.setVariantName(invoiceItem.getVariantName());

            returnItem.setSku(invoiceItem.getSku());

            returnItem.setReturnQuantity(returnQuantity);

            returnItem.setUnitPrice(invoiceItem.getUnitPrice());

            returnItem.setDiscountAmount(returnDiscount);

            returnItem.setTaxableAmount(returnTaxableAmount);

            returnItem.setReturnTotal(returnTaxableAmount);

            returnItem.setItemCondition(itemRequest.getItemCondition());

            returnItem.setNotes(itemRequest.getNotes());

            returnItems.add(returnItem);

            totalTaxableAmount = totalTaxableAmount
                    .add(returnTaxableAmount);
        }


        // 4. CALCULATE RETURN GST PROPORTIONALLY

        totalTaxableAmount = totalTaxableAmount
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal cgstAmount = ZERO;
        BigDecimal sgstAmount = ZERO;
        BigDecimal igstAmount = ZERO;
        BigDecimal totalTaxAmount = ZERO;

        BigDecimal invoiceTaxableAmount =
                invoice.getTotalTaxableAmount() != null
                        ? invoice.getTotalTaxableAmount()
                        : ZERO;

        if (Boolean.TRUE.equals(invoice.getGstEnabled())
                && invoiceTaxableAmount.compareTo(BigDecimal.ZERO) > 0) {

            cgstAmount = invoice.getCgstAmount()
                    .multiply(totalTaxableAmount)
                    .divide(invoiceTaxableAmount, 2,
                            RoundingMode.HALF_UP);

            sgstAmount = invoice.getSgstAmount()
                    .multiply(totalTaxableAmount)
                    .divide(invoiceTaxableAmount, 2,
                            RoundingMode.HALF_UP);

            igstAmount = invoice.getIgstAmount()
                    .multiply(totalTaxableAmount)
                    .divide(invoiceTaxableAmount, 2,
                            RoundingMode.HALF_UP);

            totalTaxAmount = cgstAmount
                    .add(sgstAmount)
                    .add(igstAmount);
        }


        // 5. CALCULATE REFUND AMOUNT

        BigDecimal returnAmount = totalTaxableAmount
                .add(totalTaxAmount)
                .setScale(2, RoundingMode.HALF_UP);


        // 6. SET RETURN TOTALS

        salesReturn.setTotalTaxableAmount(totalTaxableAmount);

        salesReturn.setCgstAmount(cgstAmount);

        salesReturn.setSgstAmount(sgstAmount);

        salesReturn.setIgstAmount(igstAmount);

        salesReturn.setTotalTaxAmount(totalTaxAmount);

        salesReturn.setTotalReturnAmount(returnAmount);

        salesReturn.setRefundAmount(returnAmount);

        salesReturn.setReturnStatus("COMPLETED");


        // 7. SAVE RETURN

        SalesReturn savedReturn = salesReturnRepository.save(salesReturn);


        // 8. SAVE RETURN ITEMS

        for (SalesReturnItem item : returnItems) {

            item.setSalesReturn(savedReturn);

            salesReturnItemRepository.save(item);
        }


        // 9. RETURN RESPONSE

        return mapToResponse(savedReturn);
    }


    // ==========================================
    // GET RETURN BY ID
    // ==========================================

    @Transactional(readOnly = true)
    public SalesReturnResponse getReturnById(Long returnId) {

        SalesReturn salesReturn = salesReturnRepository
                .findById(returnId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Sales return not found")
                );

        return mapToResponse(salesReturn);
    }


    // ==========================================
    // GET RETURNS BY INVOICE ID
    // ==========================================

    @Transactional(readOnly = true)
    public List<SalesReturnResponse> getReturnsByInvoiceId(
            Long invoiceId
    ) {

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
    // MAP RETURN ENTITY TO RESPONSE
    // ==========================================

    private SalesReturnResponse mapToResponse(
            SalesReturn salesReturn
    ) {

        SalesReturnResponse response = new SalesReturnResponse();

        response.setId(salesReturn.getId());

        response.setReturnNumber(salesReturn.getReturnNumber());

        response.setSalesInvoiceId(
                salesReturn.getSalesInvoice().getId()
        );

        response.setInvoiceNumber(
                salesReturn.getSalesInvoice().getInvoiceNumber()
        );

        response.setCustomerName(
                salesReturn.getSalesInvoice().getCustomerName()
        );

        response.setReturnDate(salesReturn.getReturnDate());

        response.setReturnReason(salesReturn.getReturnReason());

        response.setReturnDescription(
                salesReturn.getReturnDescription()
        );

        response.setTotalReturnAmount(
                salesReturn.getTotalReturnAmount()
        );

        response.setTotalTaxableAmount(
                salesReturn.getTotalTaxableAmount()
        );

        response.setCgstAmount(salesReturn.getCgstAmount());

        response.setSgstAmount(salesReturn.getSgstAmount());

        response.setIgstAmount(salesReturn.getIgstAmount());

        response.setTotalTaxAmount(
                salesReturn.getTotalTaxAmount()
        );

        response.setRefundAmount(salesReturn.getRefundAmount());

        response.setRefundMethod(salesReturn.getRefundMethod());

        response.setRefundReference(
                salesReturn.getRefundReference()
        );

        response.setReturnStatus(salesReturn.getReturnStatus());

        response.setNotes(salesReturn.getNotes());


        // RETURN ITEMS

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

        // PRODUCT ID IS FETCHED THROUGH SALES INVOICE ITEM

        response.setProductId(
                item.getSalesInvoiceItem().getProduct().getId()
        );

        response.setProductName(item.getProductName());

        response.setVariantName(item.getVariantName());

        response.setSku(item.getSku());

        response.setReturnQuantity(item.getReturnQuantity());

        response.setUnitPrice(item.getUnitPrice());

        response.setDiscountAmount(item.getDiscountAmount());

        response.setTaxableAmount(item.getTaxableAmount());

        response.setReturnTotal(item.getReturnTotal());

        response.setItemCondition(item.getItemCondition());

        response.setNotes(item.getNotes());

        return response;
    }
}
