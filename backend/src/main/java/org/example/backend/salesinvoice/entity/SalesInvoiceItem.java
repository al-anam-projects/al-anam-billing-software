
package org.example.backend.salesinvoice.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;

import org.example.backend.product.entity.Product;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "sales_invoice_items",
        schema = "sales_invoice",
        indexes = {
                @Index(name = "idx_invoice_item_invoice", columnList = "sales_invoice_id"),
                @Index(name = "idx_invoice_item_product", columnList = "product_id")
        }
)
@Getter
@Setter
public class SalesInvoiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    // INVOICE RELATIONSHIP

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_invoice_id", nullable = false)
    private SalesInvoice salesInvoice;


    // PRODUCT RELATIONSHIP

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;


    // PRODUCT SNAPSHOT

    @Column(nullable = false, length = 200)
    private String productName;

    @Column(length = 200)
    private String variantName;

    @Column(length = 100)
    private String sku;

    @Column(length = 100)
    private String brand;


    // QUANTITY AND PRICE

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantity;

    @Column(nullable = false, length = 20)
    private String priceType; // WHOLESALE / RETAIL

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal mrp = BigDecimal.ZERO;


    // DISCOUNT DETAILS

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal discountPercentage = BigDecimal.ZERO;


    // ITEM TAXABLE AMOUNT (BEFORE INVOICE GST)

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal taxableAmount = BigDecimal.ZERO;


    // LINE TOTAL (BEFORE INVOICE GST)

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal lineTotal = BigDecimal.ZERO;


    // TIMESTAMPS

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;


    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
