package org.example.backend.paymentreport.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethodWiseResponse {

    private String paymentMethod;

    private BigDecimal totalAmount;

    private Long totalPayments;
}