
package org.example.backend.quotation.dto.quotationitem;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class QuotationItemResponse {

    private Long id;

    private Long productId;


    // PRODUCT DETAILS

    private String productName;

    private String variantName;

    private String sku;

    private String brand;


    // QUANTITY

    private BigDecimal quantity;


    // GST

    private Boolean gstApplicable;


    // PRICE

    private String priceType;

    private BigDecimal unitPrice;

    private BigDecimal mrp;


    // DISCOUNT

    private BigDecimal discountAmount;

    private BigDecimal discountPercentage;


    // TAXABLE AMOUNT

    private BigDecimal taxableAmount;


    // GST AMOUNTS

    private BigDecimal cgstAmount;

    private BigDecimal sgstAmount;

    private BigDecimal igstAmount;

    private BigDecimal totalTaxAmount;


    // FINAL LINE TOTAL

    private BigDecimal lineTotal;

}
