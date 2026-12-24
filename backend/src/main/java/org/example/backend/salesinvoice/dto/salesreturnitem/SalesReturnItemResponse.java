
package org.example.backend.salesinvoice.dto.salesreturnitem;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class SalesReturnItemResponse {

    private Long id;

    // Original invoice item and product
    private Long salesInvoiceItemId;
    private Long productId;

    private String productName;
    private String variantName;
    private String sku;

    // Returned quantity
    private BigDecimal returnQuantity;

    // Original invoice selling price
    private BigDecimal unitPrice;

    // Actual accepted return unit price
    private BigDecimal returnUnitPrice;

    // Original discount allocated to returned quantity
    private BigDecimal discountAmount;

    // Returned taxable amount
    private BigDecimal taxableAmount;

    // Returned product GST
    private BigDecimal cgstAmount;
    private BigDecimal sgstAmount;
    private BigDecimal igstAmount;
    private BigDecimal totalTaxAmount;

    // Final returned item amount including GST
    private BigDecimal returnTotal;

    private String itemCondition;
    private String notes;
}
