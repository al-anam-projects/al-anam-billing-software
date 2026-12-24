package org.example.backend.purchasereport.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseProductWiseResponse {

    private String productName;
    private Long totalEntries;
    private BigDecimal totalQuantity;
    private BigDecimal totalPurchaseAmount;
}