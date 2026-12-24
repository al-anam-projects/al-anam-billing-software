
package org.example.backend.salesinvoice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.example.backend.salesinvoice.entity.SalesInvoice;

@Entity
@Table(
        name = "sales_returns",
        schema = "sales_invoice"
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SalesReturn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Original Sales Invoice
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "sales_invoice_id",
            nullable = false
    )
    private SalesInvoice salesInvoice;

    @Column(
            name = "return_number",
            nullable = false,
            unique = true
    )
    private String returnNumber;

    @Column(
            name = "return_date",
            nullable = false
    )
    private LocalDate returnDate;

    @Column(
            name = "return_reason",
            nullable = false
    )
    private String returnReason;

    @Column(name = "return_description")
    private String returnDescription;

    // Return amounts
    @Column(
            name = "total_taxable_amount",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal totalTaxableAmount = BigDecimal.ZERO;

    // GST is always zero for Sales Returns
    @Column(
            name = "cgst_amount",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal cgstAmount = BigDecimal.ZERO;

    @Column(
            name = "sgst_amount",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal sgstAmount = BigDecimal.ZERO;

    @Column(
            name = "igst_amount",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal igstAmount = BigDecimal.ZERO;

    @Column(
            name = "total_tax_amount",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal totalTaxAmount = BigDecimal.ZERO;

    @Column(
            name = "total_return_amount",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal totalReturnAmount = BigDecimal.ZERO;

    // Refund details
    @Column(
            name = "refund_amount",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal refundAmount = BigDecimal.ZERO;

    @Column(
            name = "refund_paid_amount",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal refundPaidAmount = BigDecimal.ZERO;

    @Column(name = "refund_method")
    private String refundMethod;

    @Column(name = "refund_reference")
    private String refundReference;

    // Customer balance adjustment
    @Column(
            name = "amount_adjusted_against_balance",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal amountAdjustedAgainstBalance = BigDecimal.ZERO;

    @Column(
            name = "excess_amount",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal excessAmount = BigDecimal.ZERO;

    @Column(name = "excess_treatment")
    private String excessTreatment;

    // Return status
    @Column(
            name = "return_status",
            nullable = false
    )
    private String returnStatus = "RETURNED";

    @Column(name = "notes")
    private String notes;

    // Timestamps
    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @Column(
            name = "updated_at",
            nullable = false
    )
    private LocalDateTime updatedAt;

    // Amount normalization
    private BigDecimal zeroAmount() {
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal normalizeAmount(BigDecimal amount) {
        if (amount == null) {
            return zeroAmount();
        }

        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private void normalizeAmounts() {

        totalTaxableAmount = normalizeAmount(totalTaxableAmount);

        // No GST on Sales Returns
        cgstAmount = zeroAmount();
        sgstAmount = zeroAmount();
        igstAmount = zeroAmount();
        totalTaxAmount = zeroAmount();

        totalReturnAmount = normalizeAmount(totalReturnAmount);

        // Refund and adjustment values remain zero
        // until a separate refund/accounting workflow is implemented.
        refundAmount = zeroAmount();
        refundPaidAmount = zeroAmount();
        amountAdjustedAgainstBalance = zeroAmount();
        excessAmount = zeroAmount();
    }

    @PrePersist
    protected void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        updatedAt = now;

        normalizeAmounts();
    }

    @PreUpdate
    protected void onUpdate() {

        updatedAt = LocalDateTime.now();

        normalizeAmounts();
    }
}
