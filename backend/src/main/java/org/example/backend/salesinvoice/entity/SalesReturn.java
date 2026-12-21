
package org.example.backend.salesinvoice.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "sales_returns",
        schema = "sales_invoice",
        indexes = {
                @Index(name = "idx_sales_return_invoice", columnList = "sales_invoice_id"),
                @Index(name = "idx_sales_return_date", columnList = "return_date")
        }
)
@Getter
@Setter
public class SalesReturn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ORIGINAL INVOICE

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_invoice_id", nullable = false)
    private SalesInvoice salesInvoice;

    // RETURN IDENTIFICATION

    @Column(nullable = false, unique = true, length = 40)
    private String returnNumber;

    @Column(nullable = false)
    private LocalDate returnDate;

    // RETURN REASON

    @Column(nullable = false, length = 50)
    private String returnReason;

    @Column(length = 500)
    private String returnDescription;

    // RETURN AMOUNTS

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalReturnAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalTaxableAmount = BigDecimal.ZERO;

    // INVOICE-LEVEL GST REVERSAL

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal cgstAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal sgstAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal igstAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalTaxAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal refundAmount = BigDecimal.ZERO;

    // REFUND METHOD

    @Column(length = 30)
    private String refundMethod;

    // CASH / UPI / BANK_TRANSFER / CREDIT_NOTE / REPLACEMENT

    @Column(length = 150)
    private String refundReference;

    // RETURN STATUS

    @Column(nullable = false, length = 30)
    private String returnStatus = "PENDING";

    // PENDING / APPROVED / REJECTED / COMPLETED

    // NOTES

    @Column(length = 500)
    private String notes;

    // TIMESTAMPS

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        createdAt = now;
        updatedAt = now;

        if (returnDate == null) {
            returnDate = LocalDate.now();
        }

        if (returnStatus == null) {
            returnStatus = "PENDING";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
