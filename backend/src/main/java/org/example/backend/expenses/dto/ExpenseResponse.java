
package org.example.backend.expenses.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@Setter
public class ExpenseResponse {

    private Long id;

    private String expenseName;

    private String category;

    private String description;

    private BigDecimal amount;

    private LocalDate expenseDate;

    private LocalTime expenseTime;

    private String paymentMethod;

    private String referenceNumber;

    private String receiptUrl;

    private String receiptPublicId;

    private String notes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
