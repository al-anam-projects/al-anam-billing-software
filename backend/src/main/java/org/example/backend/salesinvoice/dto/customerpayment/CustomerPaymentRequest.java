
package org.example.backend.salesinvoice.dto.customerpayment;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class CustomerPaymentRequest {

    @NotNull(message = "Payment amount is required")
    @DecimalMin(
            value = "0.01",
            message = "Payment amount must be greater than zero"
    )
    private BigDecimal amount;


    private LocalDate paymentDate;


    @NotBlank(message = "Payment method is required")
    @Pattern(
            regexp = "CASH|UPI|BANK_TRANSFER",
            message = "Payment method must be CASH, UPI or BANK_TRANSFER"
    )
    private String paymentMethod;


    private String transactionReference;

    private String notes;
}
