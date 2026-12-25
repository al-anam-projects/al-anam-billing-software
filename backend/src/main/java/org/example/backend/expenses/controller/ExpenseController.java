
package org.example.backend.expenses.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;


import org.example.backend.expenses.dto.ExpenseRequest;
import org.example.backend.expenses.dto.ExpenseResponse;
import org.example.backend.expenses.dto.ExpenseSummaryResponse;
import org.example.backend.expenses.service.ExpenseService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/alanam-billing/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    // CREATE EXPENSE
    @PostMapping
    public ResponseEntity<ExpenseResponse> createExpense(
            @Valid @RequestBody ExpenseRequest request
    ) {

        ExpenseResponse response =
                expenseService.createExpense(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL EXPENSES WITH FILTERS
    @GetMapping
    public ResponseEntity<List<ExpenseResponse>> getAllExpenses(

            @RequestParam(required = false)
            String search,

            @RequestParam(required = false)
            String category,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate

    ) {

        List<ExpenseResponse> response =
                expenseService.getAllExpenses(
                        search,
                        category,
                        fromDate,
                        toDate
                );

        return ResponseEntity.ok(response);
    }

    // GET EXPENSE BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ExpenseResponse> getExpenseById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                expenseService.getExpenseById(id)
        );
    }

    // UPDATE EXPENSE
    @PutMapping("/{id}")
    public ResponseEntity<ExpenseResponse> updateExpense(
            @PathVariable Long id,
            @Valid @RequestBody ExpenseRequest request
    ) {

        ExpenseResponse response =
                expenseService.updateExpense(id, request);

        return ResponseEntity.ok(response);
    }

    // DELETE EXPENSE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(
            @PathVariable Long id
    ) {

        expenseService.deleteExpense(id);

        return ResponseEntity.noContent().build();
    }

    // EXPENSE SUMMARY
    @GetMapping("/summary")
    public ResponseEntity<ExpenseSummaryResponse> getExpenseSummary(

            @RequestParam(required = false)
            String category,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate

    ) {

        return ResponseEntity.ok(
                expenseService.getExpenseSummary(
                        category,
                        fromDate,
                        toDate
                )
        );
    }
}
