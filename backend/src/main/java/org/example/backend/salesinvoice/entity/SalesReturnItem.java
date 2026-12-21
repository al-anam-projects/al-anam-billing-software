
package org.example.backend.salesinvoice.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(
        name = "sales_return_items",
        schema = "sales_invoice",
        indexes = {
                @Index(name = "idx_return_item_return", columnList = "sales_return_id"),
                @Index(name = "idx_return_item_invoice_item", columnList = "sales_invoice_item_id")
        }
)
@Getter
@Setter
public class SalesReturnItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // RETURN RELATIONSHIP

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_return_id", nullable = false)
    private SalesReturn salesReturn;

    // ORIGINAL INVOICE ITEM

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_invoice_item_id", nullable = false)
    private SalesInvoiceItem salesInvoiceItem;

    // PRODUCT SNAPSHOT

    @Column(nullable = false, length = 200)
    private String productName;

    @Column(length = 200)
    private String variantName;

    @Column(length = 100)
    private String sku;

    // RETURN QUANTITY

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal returnQuantity;

    // ORIGINAL PRICE SNAPSHOT

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    // RETURN DISCOUNT

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    // RETURN TAXABLE AMOUNT (BEFORE GST)

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal taxableAmount = BigDecimal.ZERO;

    // RETURN TOTAL (BEFORE GST)

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal returnTotal = BigDecimal.ZERO;

    // ITEM CONDITION

    @Column(length = 30)
    private String itemCondition;

    // GOOD / DAMAGED / DEFECTIVE

    @Column(length = 300)
    private String notes;
}
