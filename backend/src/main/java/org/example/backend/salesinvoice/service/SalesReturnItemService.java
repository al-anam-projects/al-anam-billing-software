
package org.example.backend.salesinvoice.service;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.example.backend.salesinvoice.entity.SalesReturn;
import org.example.backend.salesinvoice.entity.SalesReturnItem;

import org.example.backend.salesinvoice.repo.SalesReturnRepository;
import org.example.backend.salesinvoice.repo.SalesReturnItemRepository;

import org.example.backend.salesinvoice.dto.salesreturnitem.SalesReturnItemResponse;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalesReturnItemService {

    private final SalesReturnRepository salesReturnRepository;
    private final SalesReturnItemRepository salesReturnItemRepository;


    // ==========================================
    // GET ALL ITEMS BY RETURN ID
    // ==========================================

    public List<SalesReturnItemResponse> getItemsByReturnId(
            Long returnId
    ) {

        // 1. CHECK RETURN EXISTS

        salesReturnRepository.findById(returnId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Sales return not found"
                        )
                );

        // 2. FETCH RETURN ITEMS

        List<SalesReturnItem> items =
                salesReturnItemRepository
                        .findBySalesReturnIdOrderByIdAsc(returnId);

        // 3. CONVERT TO RESPONSE

        return items.stream()
                .map(this::mapToResponse)
                .toList();
    }


    // ==========================================
    // GET SINGLE RETURN ITEM
    // ==========================================

    public SalesReturnItemResponse getReturnItemById(
            Long returnId,
            Long itemId
    ) {

        // 1. CHECK RETURN EXISTS

        salesReturnRepository.findById(returnId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Sales return not found"
                        )
                );

        // 2. FETCH ITEM UNDER THAT RETURN

        SalesReturnItem item = salesReturnItemRepository
                .findById(itemId)
                .filter(returnItem ->
                        returnItem.getSalesReturn().getId().equals(returnId)
                )
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Return item not found"
                        )
                );

        return mapToResponse(item);
    }


    // ==========================================
    // MAP ENTITY TO RESPONSE
    // ==========================================

    private SalesReturnItemResponse mapToResponse(
            SalesReturnItem item
    ) {

        SalesReturnItemResponse response =
                new SalesReturnItemResponse();

        response.setId(item.getId());

        response.setSalesInvoiceItemId(
                item.getSalesInvoiceItem().getId()
        );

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
