
package org.example.backend.expenses.service;

import jakarta.persistence.criteria.Predicate;

import lombok.RequiredArgsConstructor;

import org.example.backend.expenses.dto.ExpenseRequest;
import org.example.backend.expenses.dto.ExpenseResponse;
import org.example.backend.expenses.dto.ExpenseSummaryResponse;
import org.example.backend.expenses.entity.Expense;
import org.example.backend.expenses.repo.ExpenseRepository;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class ExpenseService {

    private final ExpenseRepository expenseRepository;


    // ==========================================
    // CREATE EXPENSE
    // ==========================================

    public ExpenseResponse createExpense(ExpenseRequest request) {

        Expense expense = new Expense();

        mapRequestToEntity(request, expense);

        Expense savedExpense = expenseRepository.save(expense);

        return mapToResponse(savedExpense);
    }


    // ==========================================
    // GET ALL EXPENSES WITH FILTERS
    // ==========================================

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getAllExpenses(
            String search,
            String category,
            LocalDate fromDate,
            LocalDate toDate
    ) {

        validateDates(fromDate, toDate);

        String searchValue = clean(search);
        String categoryValue = clean(category);

        return findFilteredExpenses(
                searchValue,
                categoryValue,
                fromDate,
                toDate
        )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    // ==========================================
    // GET EXPENSE BY ID
    // ==========================================

    @Transactional(readOnly = true)
    public ExpenseResponse getExpenseById(Long id) {

        Expense expense = findExpense(id);

        return mapToResponse(expense);
    }


    // ==========================================
    // UPDATE EXPENSE
    // ==========================================

    public ExpenseResponse updateExpense(
            Long id,
            ExpenseRequest request
    ) {

        Expense expense = findExpense(id);

        mapRequestToEntity(request, expense);

        Expense updatedExpense = expenseRepository.save(expense);

        return mapToResponse(updatedExpense);
    }


    // ==========================================
    // DELETE EXPENSE
    // ==========================================

    public void deleteExpense(Long id) {

        Expense expense = findExpense(id);

        expenseRepository.delete(expense);
    }


    // ==========================================
    // EXPENSE SUMMARY
    // ==========================================

    @Transactional(readOnly = true)
    public ExpenseSummaryResponse getExpenseSummary(
            String category,
            LocalDate fromDate,
            LocalDate toDate
    ) {

        validateDates(fromDate, toDate);

        String categoryValue = clean(category);

        List<Expense> expenses = findFilteredExpenses(
                null,
                categoryValue,
                fromDate,
                toDate
        );

        BigDecimal totalAmount = BigDecimal.ZERO;

        Map<String, BigDecimal> categoryWiseTotal =
                new LinkedHashMap<>();

        for (Expense expense : expenses) {

            BigDecimal amount = expense.getAmount() == null
                    ? BigDecimal.ZERO
                    : expense.getAmount();

            totalAmount = totalAmount.add(amount);

            String expenseCategory = expense.getCategory() == null
                    ? "Other"
                    : expense.getCategory();

            categoryWiseTotal.merge(
                    expenseCategory,
                    amount,
                    BigDecimal::add
            );
        }

        ExpenseSummaryResponse response =
                new ExpenseSummaryResponse();

        response.setTotalExpenses((long) expenses.size());

        response.setTotalAmount(
                totalAmount.setScale(
                        2,
                        java.math.RoundingMode.HALF_UP
                )
        );

        response.setCategoryWiseTotal(categoryWiseTotal);

        return response;
    }


    // ==========================================
    // DYNAMIC EXPENSE FILTERING
    // ==========================================

    private List<Expense> findFilteredExpenses(
            String search,
            String category,
            LocalDate fromDate,
            LocalDate toDate
    ) {

        Specification<Expense> specification =
                (root, query, cb) -> {

                    List<Predicate> predicates =
                            new ArrayList<>();

                    // SEARCH FILTER

                    if (search != null && !search.isBlank()) {

                        String searchValue =
                                "%" + search.toLowerCase().trim() + "%";

                        Predicate nameMatch = cb.like(
                                cb.lower(root.get("expenseName")),
                                searchValue
                        );

                        Predicate descriptionMatch = cb.like(
                                cb.lower(root.get("description")),
                                searchValue
                        );

                        Predicate referenceMatch = cb.like(
                                cb.lower(root.get("referenceNumber")),
                                searchValue
                        );

                        predicates.add(
                                cb.or(
                                        nameMatch,
                                        descriptionMatch,
                                        referenceMatch
                                )
                        );
                    }


                    // CATEGORY FILTER

                    if (category != null && !category.isBlank()) {

                        predicates.add(
                                cb.equal(
                                        cb.lower(root.get("category")),
                                        category.toLowerCase().trim()
                                )
                        );
                    }


                    // FROM DATE FILTER

                    if (fromDate != null) {

                        predicates.add(
                                cb.greaterThanOrEqualTo(
                                        root.get("expenseDate"),
                                        fromDate
                                )
                        );
                    }


                    // TO DATE FILTER

                    if (toDate != null) {

                        predicates.add(
                                cb.lessThanOrEqualTo(
                                        root.get("expenseDate"),
                                        toDate
                                )
                        );
                    }

                    return cb.and(
                            predicates.toArray(new Predicate[0])
                    );
                };

        Sort sort = Sort.by(
                Sort.Order.desc("expenseDate"),
                Sort.Order.desc("createdAt")
        );

        return expenseRepository.findAll(
                specification,
                sort
        );
    }


    // ==========================================
    // FIND EXPENSE
    // ==========================================

    private Expense findExpense(Long id) {

        return expenseRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Expense not found with ID: " + id
                        )
                );
    }


    // ==========================================
    // MAP REQUEST TO ENTITY
    // ==========================================

    private void mapRequestToEntity(
            ExpenseRequest request,
            Expense expense
    ) {

        expense.setExpenseName(
                request.getExpenseName().trim()
        );

        expense.setCategory(
                request.getCategory().trim()
        );

        expense.setDescription(
                clean(request.getDescription())
        );

        expense.setAmount(
                request.getAmount()
        );

        expense.setExpenseDate(
                request.getExpenseDate()
        );

        expense.setExpenseTime(
                request.getExpenseTime()
        );

        expense.setPaymentMethod(
                request.getPaymentMethod().trim().toUpperCase()
        );

        expense.setReferenceNumber(
                clean(request.getReferenceNumber())
        );

        expense.setNotes(
                clean(request.getNotes())
        );

        expense.setReceiptUrl(
                clean(request.getReceiptUrl())
        );

        expense.setReceiptPublicId(
                clean(request.getReceiptPublicId())
        );
    }


    // ==========================================
    // MAP ENTITY TO RESPONSE
    // ==========================================

    private ExpenseResponse mapToResponse(Expense expense) {

        ExpenseResponse response = new ExpenseResponse();

        response.setId(expense.getId());

        response.setExpenseName(expense.getExpenseName());

        response.setCategory(expense.getCategory());

        response.setDescription(expense.getDescription());

        response.setAmount(expense.getAmount());

        response.setExpenseDate(expense.getExpenseDate());

        response.setExpenseTime(expense.getExpenseTime());

        response.setPaymentMethod(expense.getPaymentMethod());

        response.setReferenceNumber(expense.getReferenceNumber());

        response.setReceiptUrl(expense.getReceiptUrl());

        response.setReceiptPublicId(expense.getReceiptPublicId());

        response.setNotes(expense.getNotes());

        response.setCreatedAt(expense.getCreatedAt());

        response.setUpdatedAt(expense.getUpdatedAt());

        return response;
    }


    // ==========================================
    // VALIDATE DATE RANGE
    // ==========================================

    private void validateDates(
            LocalDate fromDate,
            LocalDate toDate
    ) {

        if (fromDate != null
                && toDate != null
                && fromDate.isAfter(toDate)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "From date cannot be after To date"
            );
        }
    }


    // ==========================================
    // CLEAN OPTIONAL STRINGS
    // ==========================================

    private String clean(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

}
