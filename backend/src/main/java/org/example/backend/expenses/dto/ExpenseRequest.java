
package org.example.backend.expenses.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class ExpenseRequest {

    @NotBlank(message = "Expense name is required")
    @Size(max = 150)
    private String expenseName;

    @NotBlank(message = "Expense category is required")
    @Size(max = 100)
    private String category;

    private String description;

    @NotNull(message = "Expense amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    private BigDecimal amount;

    @NotNull(message = "Expense date is required")
    private LocalDate expenseDate;

    private LocalTime expenseTime;

    @NotBlank(message = "Payment method is required")
    @Size(max = 30)
    private String paymentMethod;

    @Size(max = 100)
    private String referenceNumber;

    private String notes;

    @Size(max = 1000)
    private String receiptUrl;

    @Size(max = 500)
    private String receiptPublicId;
}
