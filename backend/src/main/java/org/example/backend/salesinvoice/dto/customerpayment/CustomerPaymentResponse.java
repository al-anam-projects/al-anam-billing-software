
package org.example.backend.salesinvoice.dto.customerpayment;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class CustomerPaymentResponse {

    private Long id;

    private Long salesInvoiceId;
    private String invoiceNumber;
    private String customerName;

    // PAYMENT DETAILS
    private BigDecimal amount;
    private LocalDate paymentDate;
    private String paymentMethod;
    private String transactionReference;
    private String notes;

    // PAYMENT STATUS
    // COMPLETED / REVERSED
    private String paymentStatus;

    // TIMESTAMPS
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
