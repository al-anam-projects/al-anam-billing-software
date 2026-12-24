
package org.example.backend.purchasereport.controller;

import java.time.LocalDate;

import org.example.backend.purchasereport.service.PurchaseReportService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/alanam-billing/reports/purchases")
public class PurchaseReportController {

    private final PurchaseReportService purchaseReportService;

    // PURCHASE SUMMARY
    @GetMapping("/summary")
    public ResponseEntity<?> getPurchaseSummary(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate
    ) {
        return ResponseEntity.ok(
                purchaseReportService.getPurchaseSummary(startDate, endDate)
        );
    }

    // PRODUCT-WISE
    @GetMapping("/product-wise")
    public ResponseEntity<?> getProductWiseReport(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate
    ) {
        return ResponseEntity.ok(
                purchaseReportService.getProductWiseReport(startDate, endDate)
        );
    }

    // SUPPLIER-WISE
    @GetMapping("/supplier-wise")
    public ResponseEntity<?> getSupplierWiseReport(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate
    ) {
        return ResponseEntity.ok(
                purchaseReportService.getSupplierWiseReport(startDate, endDate)
        );
    }

    // BILL-WISE
    @GetMapping("/bill-wise")
    public ResponseEntity<?> getBillWiseReport(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate
    ) {
        return ResponseEntity.ok(
                purchaseReportService.getBillWiseReport(startDate, endDate)
        );
    }
}
