package org.example.backend.paymentreport.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentHistoryResponse {

    private Long id;

    private Long salesInvoiceId;
    private String invoiceNumber;
    private LocalDate invoiceDate;

    private Long customerId;
    private String customerName;

    private BigDecimal amount;

    private LocalDate paymentDate;
    private String paymentMethod;

    private String transactionReference;
    private String notes;

    // INITIAL or ADDITIONAL
    private String paymentType;

    private String paymentStatus;

    private LocalDateTime createdAt;
}