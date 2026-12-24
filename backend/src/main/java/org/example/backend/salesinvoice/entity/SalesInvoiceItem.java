
package org.example.backend.salesinvoice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import org.example.backend.product.entity.Product;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "sales_invoice_items",
        schema = "sales_invoice",
        indexes = {
                @Index(name = "idx_sales_invoice_item_invoice", columnList = "sales_invoice_id"),
                @Index(name = "idx_sales_invoice_item_product", columnList = "product_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SalesInvoiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_invoice_id", nullable = false)
    private SalesInvoice salesInvoice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // Product snapshots
    @Column(name = "product_name", nullable = false, length = 200)
    private String productName;

    @Column(name = "variant_name", length = 150)
    private String variantName;

    @Column(name = "sku", length = 100)
    private String sku;

    @Column(name = "brand", length = 150)
    private String brand;

    // Quantity
    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantity;

    // GST applicable
    @Column(name = "gst_applicable", nullable = false)
    private Boolean gstApplicable = false;

    // WHOLESALE or RETAIL
    @Column(name = "price_type", nullable = false, length = 20)
    private String priceType;

    // Selling price snapshot
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(precision = 12, scale = 2)
    private BigDecimal mrp = BigDecimal.ZERO;

    // Discount
    @Column(name = "discount_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "discount_percentage", precision = 5, scale = 2)
    private BigDecimal discountPercentage = BigDecimal.ZERO;

    // Taxable amount after discount
    @Column(name = "taxable_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal taxableAmount = BigDecimal.ZERO;

    // GST amounts
    @Column(name = "cgst_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal cgstAmount = BigDecimal.ZERO;

    @Column(name = "sgst_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal sgstAmount = BigDecimal.ZERO;

    @Column(name = "igst_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal igstAmount = BigDecimal.ZERO;

    // Combined GST amount
    @Column(name = "total_tax_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalTaxAmount = BigDecimal.ZERO;

    // Final line amount including applicable GST
    @Column(name = "line_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal lineTotal = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {

        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }

        if (discountAmount == null) {
            discountAmount = BigDecimal.ZERO;
        }

        if (discountPercentage == null) {
            discountPercentage = BigDecimal.ZERO;
        }

        if (mrp == null) {
            mrp = BigDecimal.ZERO;
        }

        if (taxableAmount == null) {
            taxableAmount = BigDecimal.ZERO;
        }

        if (cgstAmount == null) {
            cgstAmount = BigDecimal.ZERO;
        }

        if (sgstAmount == null) {
            sgstAmount = BigDecimal.ZERO;
        }

        if (igstAmount == null) {
            igstAmount = BigDecimal.ZERO;
        }

        if (totalTaxAmount == null) {
            totalTaxAmount = BigDecimal.ZERO;
        }

        if (lineTotal == null) {
            lineTotal = BigDecimal.ZERO;
        }

        if (quantity == null) {
            quantity = BigDecimal.ZERO;
        }

        if (unitPrice == null) {
            unitPrice = BigDecimal.ZERO;
        }

        if (gstApplicable == null) {
            gstApplicable = false;
        }

        discountAmount = scale(discountAmount);
        discountPercentage = discountPercentage.setScale(2, RoundingMode.HALF_UP);
        mrp = scale(mrp);
        unitPrice = scale(unitPrice);
        taxableAmount = scale(taxableAmount);

        cgstAmount = scale(cgstAmount);
        sgstAmount = scale(sgstAmount);
        igstAmount = scale(igstAmount);
        totalTaxAmount = scale(totalTaxAmount);

        lineTotal = scale(lineTotal);
    }

    private BigDecimal scale(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
