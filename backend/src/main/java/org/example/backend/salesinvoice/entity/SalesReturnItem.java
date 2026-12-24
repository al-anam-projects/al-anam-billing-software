
package org.example.backend.salesinvoice.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(
        name = "sales_return_items",
        schema = "sales_invoice",
        indexes = {
                @Index(
                        name = "idx_sales_return_item_return",
                        columnList = "sales_return_id"
                ),
                @Index(
                        name = "idx_sales_return_item_invoice_item",
                        columnList = "sales_invoice_item_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SalesReturnItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Parent return document
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_return_id", nullable = false)
    private SalesReturn salesReturn;

    // Original invoice product reference
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_invoice_item_id", nullable = false)
    private SalesInvoiceItem salesInvoiceItem;

    // ==========================================
    // PRODUCT SNAPSHOTS
    // ==========================================

    @Column(
            name = "product_name",
            nullable = false,
            length = 200
    )
    private String productName;

    @Column(name = "variant_name", length = 150)
    private String variantName;

    @Column(name = "sku", length = 100)
    private String sku;

    // ==========================================
    // RETURN QUANTITY
    // ==========================================

    @Column(
            name = "return_quantity",
            nullable = false,
            precision = 12,
            scale = 3
    )
    private BigDecimal returnQuantity;

    // Original invoice unit price snapshot
    @Column(
            name = "unit_price",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal unitPrice;

    // Actual unit price accepted for this return
    @Column(
            name = "return_unit_price",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal returnUnitPrice = BigDecimal.ZERO;

    // No additional discount deduction
    @Column(
            name = "discount_amount",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal discountAmount = BigDecimal.ZERO;

    // Returned product value without GST
    @Column(
            name = "taxable_amount",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal taxableAmount = BigDecimal.ZERO;

    // GST fields retained for database compatibility.
    // All values must always be zero.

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

    // Final returned product amount without GST
    @Column(
            name = "return_total",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal returnTotal = BigDecimal.ZERO;

    // ==========================================
    // CONDITION AND NOTES
    // ==========================================

    @Column(name = "item_condition", length = 30)
    private String itemCondition;

    @Column(name = "notes", length = 300)
    private String notes;

    // ==========================================
    // BEFORE INSERT
    // ==========================================

    @PrePersist
    protected void onCreate() {

        normalizeAmounts();
    }

    // ==========================================
    // BEFORE UPDATE
    // ==========================================

    @PreUpdate
    protected void onUpdate() {

        normalizeAmounts();
    }

    // ==========================================
    // NORMALIZE AMOUNTS
    // ==========================================

    private void normalizeAmounts() {

        if (returnQuantity != null) {

            returnQuantity = returnQuantity.setScale(
                    3,
                    RoundingMode.HALF_UP
            );
        }

        unitPrice = scale(unitPrice);

        returnUnitPrice = scale(returnUnitPrice);

        // No additional discount deduction
        discountAmount = zeroAmount();

        taxableAmount = scale(taxableAmount);

        // No GST on Sales Returns
        cgstAmount = zeroAmount();
        sgstAmount = zeroAmount();
        igstAmount = zeroAmount();
        totalTaxAmount = zeroAmount();

        returnTotal = scale(returnTotal);
    }

    private BigDecimal zeroAmount() {

        return BigDecimal.ZERO.setScale(
                2,
                RoundingMode.HALF_UP
        );
    }

    private BigDecimal scale(BigDecimal amount) {

        return amount == null
                ? zeroAmount()
                : amount.setScale(
                2,
                RoundingMode.HALF_UP
        );
    }
}
