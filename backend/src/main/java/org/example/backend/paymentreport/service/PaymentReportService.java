
package org.example.backend.paymentreport.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;

import org.example.backend.salesinvoice.repo.CustomerPaymentRepository;
import org.example.backend.salesinvoice.repo.SalesInvoiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.example.backend.paymentreport.dto.PaymentSummaryResponse;
import org.example.backend.paymentreport.dto.BillWisePaymentResponse;
import org.example.backend.paymentreport.dto.PaymentHistoryResponse;
import org.example.backend.paymentreport.dto.PaymentMethodWiseResponse;
import org.example.backend.paymentreport.dto.CustomerWisePaymentResponse;

import org.example.backend.salesinvoice.entity.SalesInvoice;
import org.example.backend.salesinvoice.entity.CustomerPayment;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentReportService {

    private final SalesInvoiceRepository salesInvoiceRepository;
    private final CustomerPaymentRepository customerPaymentRepository;

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    // =========================================================
    // 1. PAYMENT SUMMARY
    // =========================================================

    public PaymentSummaryResponse getPaymentSummary() {

        ReportData reportData = getReportData();

        BigDecimal totalInvoice = ZERO;
        BigDecimal totalReturnAmount = ZERO;
        BigDecimal netInvoiceAmount = ZERO;
        BigDecimal totalInitialPayment = ZERO;
        BigDecimal totalAdditionalPayment = ZERO;
        BigDecimal totalReceived = ZERO;
        BigDecimal totalOutstanding = ZERO;

        long totalPayments = reportData.payments().size();

        long paidInvoices = 0;
        long partiallyPaidInvoices = 0;
        long unpaidInvoices = 0;

        Map<Long, List<CustomerPayment>> paymentsByInvoice =
                groupPaymentsByInvoice(reportData.payments());

        for (SalesInvoice invoice : reportData.invoices()) {

            BigDecimal originalAmount = amount(invoice.getGrandTotal());

            BigDecimal returnAmount =
                    amount(invoice.getTotalReturnedAmount());

            BigDecimal netAmount =
                    calculateNetAmount(originalAmount, returnAmount);

            List<CustomerPayment> invoicePayments =
                    paymentsByInvoice.getOrDefault(
                            invoice.getId(),
                            new ArrayList<>()
                    );

            PaymentBreakdown breakdown =
                    calculatePaymentBreakdown(invoicePayments);

            BigDecimal received = breakdown.totalReceived();

            BigDecimal outstanding =
                    calculateOutstanding(netAmount, received);

            String status =
                    calculatePaymentStatus(netAmount, received);

            totalInvoice = totalInvoice.add(originalAmount);
            totalReturnAmount = totalReturnAmount.add(returnAmount);
            netInvoiceAmount = netInvoiceAmount.add(netAmount);

            totalInitialPayment =
                    totalInitialPayment.add(breakdown.initialPayment());

            totalAdditionalPayment =
                    totalAdditionalPayment.add(breakdown.additionalPayment());

            totalReceived = totalReceived.add(received);
            totalOutstanding = totalOutstanding.add(outstanding);

            switch (status) {
                case "PAID" -> paidInvoices++;
                case "PARTIALLY_PAID" -> partiallyPaidInvoices++;
                default -> unpaidInvoices++;
            }
        }

        return new PaymentSummaryResponse(
                money(totalInvoice),
                money(totalReturnAmount),
                money(netInvoiceAmount),
                money(totalInitialPayment),
                money(totalAdditionalPayment),
                money(totalReceived),
                money(totalOutstanding),
                totalPayments,
                (long) reportData.invoices().size(),
                paidInvoices,
                partiallyPaidInvoices,
                unpaidInvoices
        );
    }

    // =========================================================
    // 2. BILL-WISE PAYMENT REPORT
    // =========================================================

    public List<BillWisePaymentResponse> getBillWisePayments() {

        ReportData reportData = getReportData();

        Map<Long, List<CustomerPayment>> paymentsByInvoice =
                groupPaymentsByInvoice(reportData.payments());

        List<BillWisePaymentResponse> response = new ArrayList<>();

        for (SalesInvoice invoice : reportData.invoices()) {

            BigDecimal originalAmount =
                    amount(invoice.getGrandTotal());

            BigDecimal returnAmount =
                    amount(invoice.getTotalReturnedAmount());

            BigDecimal netAmount =
                    calculateNetAmount(originalAmount, returnAmount);

            List<CustomerPayment> invoicePayments =
                    paymentsByInvoice.getOrDefault(
                            invoice.getId(),
                            new ArrayList<>()
                    );

            PaymentBreakdown breakdown =
                    calculatePaymentBreakdown(invoicePayments);

            BigDecimal received = breakdown.totalReceived();

            BigDecimal outstanding =
                    calculateOutstanding(netAmount, received);

            String status =
                    calculatePaymentStatus(netAmount, received);

            response.add(new BillWisePaymentResponse(
                    invoice.getId(),
                    invoice.getInvoiceNumber(),
                    invoice.getInvoiceDate(),
                    invoice.getCustomer() != null
                            ? invoice.getCustomer().getId()
                            : null,
                    invoice.getCustomerName(),
                    money(originalAmount),
                    money(returnAmount),
                    money(netAmount),
                    money(breakdown.initialPayment()),
                    money(breakdown.additionalPayment()),
                    money(received),
                    money(outstanding),
                    status
            ));
        }

        return response;
    }

    // =========================================================
    // 3. PAYMENT HISTORY
    // =========================================================

    public List<PaymentHistoryResponse> getPaymentHistory() {

        ReportData reportData = getReportData();

        Map<Long, String> paymentTypes =
                buildPaymentTypeMap(reportData.payments());

        return reportData.payments()
                .stream()
                .sorted(
                        Comparator
                                .comparing(
                                        CustomerPayment::getPaymentDate,
                                        Comparator.nullsLast(Comparator.reverseOrder())
                                )
                                .thenComparing(
                                        CustomerPayment::getId,
                                        Comparator.nullsLast(Comparator.reverseOrder())
                                )
                )
                .map(payment -> {

                    SalesInvoice invoice = payment.getSalesInvoice();

                    Long invoiceId = invoice.getId();

                    Long customerId = invoice.getCustomer() != null
                            ? invoice.getCustomer().getId()
                            : null;

                    return new PaymentHistoryResponse(
                            payment.getId(),
                            invoiceId,
                            invoice.getInvoiceNumber(),
                            invoice.getInvoiceDate(),
                            customerId,
                            invoice.getCustomerName(),
                            money(payment.getAmount()),
                            payment.getPaymentDate(),
                            payment.getPaymentMethod(),
                            payment.getTransactionReference(),
                            payment.getNotes(),
                            paymentTypes.getOrDefault(
                                    payment.getId(),
                                    "ADDITIONAL"
                            ),
                            payment.getPaymentStatus(),
                            payment.getCreatedAt()
                    );
                })
                .collect(Collectors.toList());
    }

    // =========================================================
    // 4. PAYMENT METHOD-WISE REPORT
    // =========================================================

    public List<PaymentMethodWiseResponse> getPaymentMethodWiseReport() {

        ReportData reportData = getReportData();

        Map<String, List<CustomerPayment>> groupedPayments =
                reportData.payments()
                        .stream()
                        .collect(Collectors.groupingBy(
                                payment -> payment.getPaymentMethod() == null
                                        ? "UNKNOWN"
                                        : payment.getPaymentMethod(),
                                LinkedHashMap::new,
                                Collectors.toList()
                        ));

        List<PaymentMethodWiseResponse> response = new ArrayList<>();

        for (Map.Entry<String, List<CustomerPayment>> entry
                : groupedPayments.entrySet()) {

            BigDecimal totalAmount = entry.getValue()
                    .stream()
                    .map(payment -> amount(payment.getAmount()))
                    .reduce(ZERO, BigDecimal::add);

            response.add(new PaymentMethodWiseResponse(
                    entry.getKey(),
                    money(totalAmount),
                    (long) entry.getValue().size()
            ));
        }

        return response;
    }

    // =========================================================
    // 5. CUSTOMER-WISE PAYMENT REPORT
    // =========================================================

    public List<CustomerWisePaymentResponse> getCustomerWisePayments() {

        ReportData reportData = getReportData();

        Map<Long, List<CustomerPayment>> paymentsByInvoice =
                groupPaymentsByInvoice(reportData.payments());

        Map<Long, CustomerTotals> customerTotalsMap =
                new LinkedHashMap<>();

        for (SalesInvoice invoice : reportData.invoices()) {

            Long customerId = invoice.getCustomer() != null
                    ? invoice.getCustomer().getId()
                    : null;

            if (customerId == null) {
                continue;
            }

            CustomerTotals totals = customerTotalsMap.computeIfAbsent(
                    customerId,
                    id -> new CustomerTotals(
                            id,
                            invoice.getCustomerName()
                    )
            );

            BigDecimal originalAmount =
                    amount(invoice.getGrandTotal());

            BigDecimal returnAmount =
                    amount(invoice.getTotalReturnedAmount());

            BigDecimal netAmount =
                    calculateNetAmount(originalAmount, returnAmount);

            List<CustomerPayment> invoicePayments =
                    paymentsByInvoice.getOrDefault(
                            invoice.getId(),
                            new ArrayList<>()
                    );

            PaymentBreakdown breakdown =
                    calculatePaymentBreakdown(invoicePayments);

            BigDecimal received = breakdown.totalReceived();

            BigDecimal outstanding =
                    calculateOutstanding(netAmount, received);

            String status =
                    calculatePaymentStatus(netAmount, received);

            totals.totalInvoice =
                    totals.totalInvoice.add(originalAmount);

            totals.totalReturnAmount =
                    totals.totalReturnAmount.add(returnAmount);

            totals.netInvoiceAmount =
                    totals.netInvoiceAmount.add(netAmount);

            totals.totalInitialPayment =
                    totals.totalInitialPayment.add(
                            breakdown.initialPayment()
                    );

            totals.totalAdditionalPayment =
                    totals.totalAdditionalPayment.add(
                            breakdown.additionalPayment()
                    );

            totals.totalReceived =
                    totals.totalReceived.add(received);

            totals.outstanding =
                    totals.outstanding.add(outstanding);

            totals.totalInvoices++;

            totals.totalPayments += invoicePayments.size();

            switch (status) {
                case "PAID" -> totals.paidInvoices++;
                case "PARTIALLY_PAID" -> totals.partiallyPaidInvoices++;
                default -> totals.unpaidInvoices++;
            }
        }

        return customerTotalsMap.values()
                .stream()
                .map(totals -> new CustomerWisePaymentResponse(
                        totals.customerId,
                        totals.customerName,
                        money(totals.totalInvoice),
                        money(totals.totalReturnAmount),
                        money(totals.netInvoiceAmount),
                        money(totals.totalInitialPayment),
                        money(totals.totalAdditionalPayment),
                        money(totals.totalReceived),
                        money(totals.outstanding),
                        totals.totalInvoices,
                        totals.totalPayments,
                        totals.paidInvoices,
                        totals.partiallyPaidInvoices,
                        totals.unpaidInvoices
                ))
                .collect(Collectors.toList());
    }

    // =========================================================
    // COMMON REPORT DATA
    // =========================================================

    private ReportData getReportData() {

        List<SalesInvoice> invoices =
                salesInvoiceRepository
                        .findByInvoiceStatusOrderByInvoiceDateDesc("CONFIRMED");

        Set<Long> invoiceIds = invoices.stream()
                .map(SalesInvoice::getId)
                .collect(Collectors.toCollection(HashSet::new));

        List<CustomerPayment> payments =
                customerPaymentRepository
                        .findAllByOrderByPaymentDateDesc()
                        .stream()
                        .filter(payment ->
                                payment.getSalesInvoice() != null
                                        && invoiceIds.contains(
                                        payment.getSalesInvoice().getId()
                                )
                        )
                        .filter(payment ->
                                "COMPLETED".equalsIgnoreCase(
                                        payment.getPaymentStatus()
                                )
                        )
                        .collect(Collectors.toList());

        return new ReportData(invoices, payments);
    }

    // =========================================================
    // GROUP PAYMENTS BY INVOICE
    // =========================================================

    private Map<Long, List<CustomerPayment>> groupPaymentsByInvoice(
            List<CustomerPayment> payments
    ) {

        return payments.stream()
                .collect(Collectors.groupingBy(
                        payment -> payment.getSalesInvoice().getId()
                ));
    }

    // =========================================================
    // INITIAL AND ADDITIONAL PAYMENT BREAKDOWN
    // =========================================================

    private PaymentBreakdown calculatePaymentBreakdown(
            List<CustomerPayment> payments
    ) {

        List<CustomerPayment> sortedPayments = payments.stream()
                .sorted(
                        Comparator
                                .comparing(
                                        CustomerPayment::getId,
                                        Comparator.nullsLast(Comparator.naturalOrder())
                                )
                )
                .collect(Collectors.toList());

        BigDecimal initialPayment = ZERO;
        BigDecimal additionalPayment = ZERO;

        boolean firstPayment = true;

        for (CustomerPayment payment : sortedPayments) {

            BigDecimal paymentAmount = amount(payment.getAmount());

            if (firstPayment) {
                initialPayment =
                        initialPayment.add(paymentAmount);

                firstPayment = false;

            } else {
                additionalPayment =
                        additionalPayment.add(paymentAmount);
            }
        }

        BigDecimal totalReceived =
                initialPayment.add(additionalPayment);

        return new PaymentBreakdown(
                money(initialPayment),
                money(additionalPayment),
                money(totalReceived)
        );
    }

    // =========================================================
    // PAYMENT TYPE MAP FOR HISTORY
    // =========================================================

    private Map<Long, String> buildPaymentTypeMap(
            List<CustomerPayment> payments
    ) {

        Map<Long, List<CustomerPayment>> groupedPayments =
                groupPaymentsByInvoice(payments);

        Map<Long, String> paymentTypes = new HashMap<>();

        for (List<CustomerPayment> invoicePayments
                : groupedPayments.values()) {

            List<CustomerPayment> sortedPayments =
                    invoicePayments.stream()
                            .sorted(
                                    Comparator.comparing(
                                            CustomerPayment::getId,
                                            Comparator.nullsLast(
                                                    Comparator.naturalOrder()
                                            )
                                    )
                            )
                            .collect(Collectors.toList());

            boolean firstPayment = true;

            for (CustomerPayment payment : sortedPayments) {

                paymentTypes.put(
                        payment.getId(),
                        firstPayment ? "INITIAL" : "ADDITIONAL"
                );

                firstPayment = false;
            }
        }

        return paymentTypes;
    }

    // =========================================================
    // CALCULATION HELPERS
    // =========================================================

    private BigDecimal calculateNetAmount(
            BigDecimal originalAmount,
            BigDecimal returnAmount
    ) {

        BigDecimal netAmount =
                originalAmount.subtract(returnAmount);

        if (netAmount.compareTo(ZERO) < 0) {
            return ZERO;
        }

        return money(netAmount);
    }

    private BigDecimal calculateOutstanding(
            BigDecimal netAmount,
            BigDecimal received
    ) {

        BigDecimal outstanding =
                netAmount.subtract(received);

        if (outstanding.compareTo(ZERO) < 0) {
            return ZERO;
        }

        return money(outstanding);
    }

    private String calculatePaymentStatus(
            BigDecimal netAmount,
            BigDecimal received
    ) {

        if (netAmount.compareTo(ZERO) <= 0
                || received.compareTo(netAmount) >= 0) {

            return "PAID";
        }

        if (received.compareTo(ZERO) > 0) {
            return "PARTIALLY_PAID";
        }

        return "UNPAID";
    }

    private BigDecimal amount(BigDecimal value) {

        if (value == null) {
            return ZERO;
        }

        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal money(BigDecimal value) {

        if (value == null) {
            return ZERO;
        }

        return value.setScale(2, RoundingMode.HALF_UP);
    }

    // =========================================================
    // INTERNAL RECORDS AND CLASSES
    // =========================================================

    private record ReportData(
            List<SalesInvoice> invoices,
            List<CustomerPayment> payments
    ) {
    }

    private record PaymentBreakdown(
            BigDecimal initialPayment,
            BigDecimal additionalPayment,
            BigDecimal totalReceived
    ) {
    }

    private static class CustomerTotals {

        private Long customerId;
        private String customerName;

        private BigDecimal totalInvoice = ZERO;
        private BigDecimal totalReturnAmount = ZERO;
        private BigDecimal netInvoiceAmount = ZERO;

        private BigDecimal totalInitialPayment = ZERO;
        private BigDecimal totalAdditionalPayment = ZERO;

        private BigDecimal totalReceived = ZERO;
        private BigDecimal outstanding = ZERO;

        private Long totalInvoices = 0L;
        private Long totalPayments = 0L;

        private Long paidInvoices = 0L;
        private Long partiallyPaidInvoices = 0L;
        private Long unpaidInvoices = 0L;

        private CustomerTotals(
                Long customerId,
                String customerName
        ) {
            this.customerId = customerId;
            this.customerName = customerName;
        }
    }
}
