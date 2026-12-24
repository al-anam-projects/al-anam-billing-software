package org.example.backend.salesreport.controller;

import java.time.LocalDate;
import java.util.List;

import org.example.backend.salesreport.dto.CategoryWiseSalesResponse;
import org.example.backend.salesreport.dto.CustomerWiseSalesResponse;
import org.example.backend.salesreport.dto.InvoiceWiseSalesResponse;
import org.example.backend.salesreport.dto.ProductWiseSalesResponse;
import org.example.backend.salesreport.dto.SalesReportSummaryResponse;
import org.example.backend.salesreport.dto.SalesReturnReportResponse;
import org.example.backend.salesreport.service.SalesReportService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/alanam-billing/reports/sales")
public class SalesReportController {

    private final SalesReportService salesReportService;

    public SalesReportController(
            SalesReportService salesReportService) {
        this.salesReportService = salesReportService;
    }

    // ==============================
    // SALES SUMMARY
    // ==============================

    @GetMapping("/summary")
    public ResponseEntity<SalesReportSummaryResponse> getSalesSummary(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        return ResponseEntity.ok(
                salesReportService.getSalesSummary(
                        startDate, endDate
                )
        );
    }

    // ==============================
    // PRODUCT-WISE SALES
    // ==============================

    @GetMapping("/product-wise")
    public ResponseEntity<List<ProductWiseSalesResponse>>
    getProductWiseSales(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        return ResponseEntity.ok(
                salesReportService.getProductWiseSales(
                        startDate, endDate
                )
        );
    }

    // ==============================
    // CATEGORY-WISE SALES
    // ==============================

    @GetMapping("/category-wise")
    public ResponseEntity<List<CategoryWiseSalesResponse>>
    getCategoryWiseSales(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        return ResponseEntity.ok(
                salesReportService.getCategoryWiseSales(
                        startDate, endDate
                )
        );
    }

    // ==============================
    // INVOICE-WISE SALES
    // ==============================

    @GetMapping("/invoice-wise")
    public ResponseEntity<List<InvoiceWiseSalesResponse>>
    getInvoiceWiseSales(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        return ResponseEntity.ok(
                salesReportService.getInvoiceWiseSales(
                        startDate, endDate
                )
        );
    }

    // ==============================
    // CUSTOMER-WISE SALES
    // ==============================

    @GetMapping("/customer-wise")
    public ResponseEntity<List<CustomerWiseSalesResponse>>
    getCustomerWiseSales(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        return ResponseEntity.ok(
                salesReportService.getCustomerWiseSales(
                        startDate, endDate
                )
        );
    }

    // ==============================
    // SALES RETURNS
    // ==============================

    @GetMapping("/returns")
    public ResponseEntity<List<SalesReturnReportResponse>>
    getSalesReturns(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        return ResponseEntity.ok(
                salesReportService.getSalesReturns(
                        startDate, endDate
                )
        );
    }
}