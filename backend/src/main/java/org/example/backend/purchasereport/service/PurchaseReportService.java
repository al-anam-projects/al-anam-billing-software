package org.example.backend.purchasereport.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.example.backend.purchasereport.dto.PurchaseBillWiseResponse;
import org.example.backend.purchasereport.dto.PurchaseProductWiseResponse;
import org.example.backend.purchasereport.dto.PurchaseSummaryResponse;
import org.example.backend.purchasereport.dto.PurchaseSupplierWiseResponse;
import org.example.backend.purchasereport.repo.PurchaseReportRepository;
import org.example.backend.supplier.entity.SupplierBill;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseReportService {

    private final PurchaseReportRepository purchaseReportRepository;

    // SUMMARY REPORT
    public PurchaseSummaryResponse getPurchaseSummary(
            LocalDate startDate,
            LocalDate endDate
    ) {

        Long totalBills = purchaseReportRepository.countBills(
                startDate, endDate
        );

        Long totalItems = purchaseReportRepository.countItems(
                startDate, endDate
        );

        BigDecimal totalQuantity = purchaseReportRepository.getTotalQuantity(
                startDate, endDate
        );

        BigDecimal totalAmount =
                purchaseReportRepository.getTotalPurchaseAmount(
                        startDate, endDate
                );

        return new PurchaseSummaryResponse(
                totalBills,
                totalItems,
                totalQuantity,
                totalAmount
        );
    }

    // PRODUCT-WISE REPORT
    public List<PurchaseProductWiseResponse> getProductWiseReport(
            LocalDate startDate,
            LocalDate endDate
    ) {

        return purchaseReportRepository.getProductWiseReport(
                startDate, endDate
        );
    }

    // SUPPLIER-WISE REPORT
    public List<PurchaseSupplierWiseResponse> getSupplierWiseReport(
            LocalDate startDate,
            LocalDate endDate
    ) {

        return purchaseReportRepository.getSupplierWiseReport(
                startDate, endDate
        );
    }

    // BILL-WISE REPORT
    public List<PurchaseBillWiseResponse> getBillWiseReport(
            LocalDate startDate,
            LocalDate endDate
    ) {

        List<SupplierBill> bills =
                purchaseReportRepository.getBillWiseReport(
                        startDate, endDate
                );

        return bills.stream()
                .map(bill -> new PurchaseBillWiseResponse(
                        bill.getId(),
                        bill.getSupplierInvoiceNumber(),
                        bill.getPurchaseDate(),
                        bill.getSupplier().getId(),
                        bill.getSupplier().getSupplierName(),
                        bill.getTotalAmount(),
                        bill.getPaymentDate(),
                        bill.getTransactionType(),
                        bill.getTransactionReference()
                ))
                .toList();
    }
}