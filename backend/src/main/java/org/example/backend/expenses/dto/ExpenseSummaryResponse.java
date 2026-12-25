
package org.example.backend.expenses.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Map;

@Getter
@Setter
public class ExpenseSummaryResponse {

    private Long totalExpenses;

    private BigDecimal totalAmount;

    private Map<String, BigDecimal> categoryWiseTotal;
}
