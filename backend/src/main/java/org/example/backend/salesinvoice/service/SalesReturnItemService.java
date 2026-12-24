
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

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalesReturnItemService {

    private final SalesReturnRepository salesReturnRepository;
    private final SalesReturnItemRepository salesReturnItemRepository;

    private static final BigDecimal ZERO =
            BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    // ==========================================
    // GET ALL ITEMS BY RETURN ID
    // ==========================================

    public List<SalesReturnItemResponse> getItemsByReturnId(Long returnId) {

        if (returnId == null) {
            throw new IllegalArgumentException(
                    "Return ID is required"
            );
        }

        // Check whether return exists
        salesReturnRepository.findById(returnId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Sales return not found"
                        )
                );

        // Fetch return items
        List<SalesReturnItem> items =
                salesReturnItemRepository
                        .findBySalesReturnIdOrderByIdAsc(returnId);

        // Convert to response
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

        if (returnId == null || itemId == null) {
            throw new IllegalArgumentException(
                    "Return ID and item ID are required"
            );
        }

        // Check return exists
        salesReturnRepository.findById(returnId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Sales return not found"
                        )
                );

        // Find item
        SalesReturnItem item = salesReturnItemRepository
                .findById(itemId)
                .filter(returnItem ->
                        returnItem.getSalesReturn() != null
                                && returnItem.getSalesReturn()
                                .getId().equals(returnId)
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
                item.getSalesInvoiceItem().getProduct() != null
                        ? item.getSalesInvoiceItem()
                        .getProduct().getId()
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

        // Sales Returns do not have GST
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
