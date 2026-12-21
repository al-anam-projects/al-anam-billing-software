
package org.example.backend.salesinvoice.service;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.example.backend.salesinvoice.entity.SalesInvoice;
import org.example.backend.salesinvoice.entity.SalesInvoiceItem;

import org.example.backend.salesinvoice.repo.SalesInvoiceRepository;
import org.example.backend.salesinvoice.repo.SalesInvoiceItemRepository;

import org.example.backend.salesinvoice.dto.salesinvoiceitem.SalesInvoiceItemResponse;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalesInvoiceItemService {

    private final SalesInvoiceRepository salesInvoiceRepository;
    private final SalesInvoiceItemRepository salesInvoiceItemRepository;

    // ==========================================
    // GET ALL ITEMS BY INVOICE ID
    // ==========================================

    public List<SalesInvoiceItemResponse> getItemsByInvoiceId(
            Long invoiceId
    ) {

        // 1. CHECK INVOICE EXISTS

        salesInvoiceRepository.findById(invoiceId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Invoice not found")
                );

        // 2. FETCH ITEMS

        List<SalesInvoiceItem> items =
                salesInvoiceItemRepository
                        .findBySalesInvoiceIdOrderByIdAsc(invoiceId);

        // 3. CONVERT TO RESPONSE

        return items.stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ==========================================
    // GET SINGLE INVOICE ITEM
    // ==========================================

    public SalesInvoiceItemResponse getInvoiceItemById(
            Long invoiceId,
            Long itemId
    ) {

        // 1. CHECK INVOICE EXISTS

        SalesInvoice invoice = salesInvoiceRepository.findById(invoiceId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Invoice not found")
                );

        // 2. FETCH ITEM UNDER THAT INVOICE

        SalesInvoiceItem item = salesInvoiceItemRepository
                .findByIdAndSalesInvoiceId(itemId, invoiceId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Invoice item not found"
                        )
                );

        return mapToResponse(item);
    }

    // ==========================================
    // MAP ENTITY TO RESPONSE
    // ==========================================

    private SalesInvoiceItemResponse mapToResponse(
            SalesInvoiceItem item
    ) {

        SalesInvoiceItemResponse response =
                new SalesInvoiceItemResponse();

        response.setId(item.getId());

        response.setProductId(item.getProduct().getId());

        response.setProductName(item.getProductName());

        response.setVariantName(item.getVariantName());

        response.setSku(item.getSku());

        response.setBrand(item.getBrand());

        response.setQuantity(item.getQuantity());

        response.setPriceType(item.getPriceType());

        response.setUnitPrice(item.getUnitPrice());

        response.setMrp(item.getMrp());

        response.setDiscountAmount(item.getDiscountAmount());

        response.setDiscountPercentage(
                item.getDiscountPercentage()
        );

        response.setTaxableAmount(item.getTaxableAmount());

        response.setLineTotal(item.getLineTotal());

        return response;
    }
}
