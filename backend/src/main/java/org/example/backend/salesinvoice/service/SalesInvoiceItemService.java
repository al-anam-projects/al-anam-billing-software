
package org.example.backend.salesinvoice.service;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    // =====================================================
    // GET ALL ITEMS BY INVOICE ID
    // =====================================================

    public List<SalesInvoiceItemResponse> getItemsByInvoiceId(
            Long invoiceId
    ) {

        if (invoiceId == null || invoiceId <= 0) {
            throw new IllegalArgumentException("Invalid invoice ID");
        }

        salesInvoiceRepository.findById(invoiceId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Invoice not found")
                );

        List<SalesInvoiceItem> items =
                salesInvoiceItemRepository
                        .findBySalesInvoiceIdOrderByIdAsc(invoiceId);

        return items.stream()
                .map(this::mapToResponse)
                .toList();
    }

    // =====================================================
    // GET SINGLE INVOICE ITEM
    // =====================================================

    public SalesInvoiceItemResponse getInvoiceItemById(
            Long invoiceId,
            Long itemId
    ) {

        if (invoiceId == null || invoiceId <= 0) {
            throw new IllegalArgumentException("Invalid invoice ID");
        }

        if (itemId == null || itemId <= 0) {
            throw new IllegalArgumentException("Invalid invoice item ID");
        }

        salesInvoiceRepository.findById(invoiceId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Invoice not found")
                );

        SalesInvoiceItem item = salesInvoiceItemRepository
                .findByIdAndSalesInvoiceId(itemId, invoiceId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Invoice item not found")
                );

        return mapToResponse(item);
    }

    // =====================================================
    // MAP ENTITY TO RESPONSE
    // =====================================================

    private SalesInvoiceItemResponse mapToResponse(
            SalesInvoiceItem item
    ) {

        SalesInvoiceItemResponse response =
                new SalesInvoiceItemResponse();

        response.setId(item.getId());

        response.setProductId(
                item.getProduct() != null
                        ? item.getProduct().getId()
                        : null
        );

        response.setProductName(item.getProductName());
        response.setVariantName(item.getVariantName());
        response.setSku(item.getSku());
        response.setBrand(item.getBrand());

        response.setQuantity(item.getQuantity());
        response.setGstApplicable(item.getGstApplicable());

        response.setPriceType(item.getPriceType());

        response.setUnitPrice(item.getUnitPrice());
        response.setMrp(item.getMrp());

        response.setDiscountAmount(item.getDiscountAmount());
        response.setDiscountPercentage(item.getDiscountPercentage());

        response.setTaxableAmount(item.getTaxableAmount());

        response.setCgstAmount(item.getCgstAmount());
        response.setSgstAmount(item.getSgstAmount());
        response.setIgstAmount(item.getIgstAmount());
        response.setTotalTaxAmount(item.getTotalTaxAmount());

        response.setLineTotal(item.getLineTotal());

        return response;
    }
}
