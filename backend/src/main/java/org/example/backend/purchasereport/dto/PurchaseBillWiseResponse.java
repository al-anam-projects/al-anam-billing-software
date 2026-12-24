package org.example.backend.purchasereport.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.example.backend.supplier.entity.SupplierPaymentMethod;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseBillWiseResponse {

    private Long billId;
    private String supplierInvoiceNumber;
    private LocalDate purchaseDate;

    private Long supplierId;
    private String supplierName;

    private BigDecimal totalAmount;

    private LocalDate paymentDate;
    private SupplierPaymentMethod transactionType;
    private String transactionReference;
}