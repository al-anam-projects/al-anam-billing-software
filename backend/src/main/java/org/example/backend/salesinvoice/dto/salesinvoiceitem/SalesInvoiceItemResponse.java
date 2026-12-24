
package org.example.backend.salesinvoice.dto.salesinvoiceitem;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class SalesInvoiceItemResponse {

    private Long id;

    private Long productId;

    private String productName;
    private String variantName;
    private String sku;
    private String brand;

    private BigDecimal quantity;

    private Boolean gstApplicable;

    private String priceType;

    private BigDecimal unitPrice;
    private BigDecimal mrp;

    private BigDecimal discountAmount;
    private BigDecimal discountPercentage;

    private BigDecimal taxableAmount;

    // GST amounts
    private BigDecimal cgstAmount;
    private BigDecimal sgstAmount;
    private BigDecimal igstAmount;
    private BigDecimal totalTaxAmount;

    // Final amount including GST
    private BigDecimal lineTotal;
}
