
package org.example.backend.salesinvoice.dto.salesreturnitem;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class SalesReturnItemResponse {

    private Long id;

    private Long salesInvoiceItemId;

    private Long productId;

    private String productName;

    private String variantName;

    private String sku;

    private BigDecimal returnQuantity;

    private BigDecimal unitPrice;

    private BigDecimal discountAmount;

    // BEFORE GST

    private BigDecimal taxableAmount;

    private BigDecimal returnTotal;

    private String itemCondition;

    private String notes;
}
