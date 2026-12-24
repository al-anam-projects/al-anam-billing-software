
package org.example.backend.salesinvoice.dto.customerpayment;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class CustomerPaymentRequest {

    // PAYMENT AMOUNT
    @NotNull(message = "Payment amount is required")
    @DecimalMin(
            value = "0.01",
            message = "Payment amount must be greater than zero"
    )
    private BigDecimal amount;

    // PAYMENT DATE
    private LocalDate paymentDate;

    // PAYMENT METHOD
    @NotBlank(message = "Payment method is required")
    @Pattern(
            regexp = "^(CASH|UPI|BANK_TRANSFER)$",
            message = "Payment method must be CASH, UPI or BANK_TRANSFER"
    )
    private String paymentMethod;

    // TRANSACTION DETAILS
    @Size(max = 150, message = "Transaction reference cannot exceed 150 characters")
    private String transactionReference;

    // NOTES
    @Size(max = 500, message = "Payment notes cannot exceed 500 characters")
    private String notes;
}
