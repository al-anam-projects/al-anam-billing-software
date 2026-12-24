
package org.example.backend.salesinvoice.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import lombok.RequiredArgsConstructor;

import org.hibernate.Session;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.example.backend.bussinessSetings.entity.BusinessSettings;
import org.example.backend.bussinessSetings.repo.BusinessSettingsRepository;

import org.example.backend.customer.entity.Customer;
import org.example.backend.customer.repo.CustomerRepository;

import org.example.backend.product.entity.Product;
import org.example.backend.product.repo.ProductRepository;

import org.example.backend.salesinvoice.entity.SalesInvoice;
import org.example.backend.salesinvoice.entity.SalesInvoiceItem;
import org.example.backend.salesinvoice.entity.CustomerPayment;

import org.example.backend.salesinvoice.repo.SalesInvoiceRepository;
import org.example.backend.salesinvoice.repo.SalesInvoiceItemRepository;
import org.example.backend.salesinvoice.repo.CustomerPaymentRepository;

import org.example.backend.salesinvoice.dto.salesinvoice.SalesInvoiceRequest;
import org.example.backend.salesinvoice.dto.salesinvoice.SalesInvoiceResponse;

import org.example.backend.salesinvoice.dto.salesinvoiceitem.SalesInvoiceItemRequest;
import org.example.backend.salesinvoice.dto.salesinvoiceitem.SalesInvoiceItemResponse;

import org.example.backend.salesinvoice.dto.customerpayment.CustomerPaymentRequest;
import org.example.backend.salesinvoice.dto.customerpayment.CustomerPaymentResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.sql.PreparedStatement;

import java.time.LocalDate;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class SalesInvoiceService {

    private final SalesInvoiceRepository salesInvoiceRepository;
    private final SalesInvoiceItemRepository salesInvoiceItemRepository;
    private final CustomerPaymentRepository customerPaymentRepository;

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final BusinessSettingsRepository businessSettingsRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private static final BigDecimal CGST_RATE = new BigDecimal("9.00");
    private static final BigDecimal SGST_RATE = new BigDecimal("9.00");
    private static final BigDecimal IGST_RATE = new BigDecimal("18.00");

    private static final BigDecimal ZERO = new BigDecimal("0.00");
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    // =====================================================
    // CREATE SALES INVOICE
    // =====================================================

    public SalesInvoiceResponse createInvoice(SalesInvoiceRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Invoice request is required");
        }

        if (request.getCustomerId() == null) {
            throw new IllegalArgumentException("Customer is required");
        }

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one invoice item is required"
            );
        }

        // 1. PRICE TYPE

        if (request.getPriceType() == null) {
            throw new IllegalArgumentException("Price type is required");
        }

        String priceType = request.getPriceType()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!priceType.equals("WHOLESALE")
                && !priceType.equals("RETAIL")) {
            throw new IllegalArgumentException(
                    "Price type must be WHOLESALE or RETAIL"
            );
        }

        // 2. CUSTOMER

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Customer not found")
                );

        // 3. ACTIVE BUSINESS SETTINGS

        BusinessSettings business = businessSettingsRepository
                .findFirstByStatusTrue()
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Active business settings not found"
                        )
                );

        // 4. INVOICE DATE

        LocalDate invoiceDate = request.getInvoiceDate() != null
                ? request.getInvoiceDate()
                : LocalDate.now();

        // 5. GST CONFIGURATION

        boolean gstEnabled = Boolean.TRUE.equals(request.getGstEnabled());

        if (gstEnabled) {

            if (!"REGULAR".equalsIgnoreCase(
                    business.getGstRegistrationType()
            )) {
                throw new IllegalArgumentException(
                        "GST can only be applied using a regular GST registration"
                );
            }

            if (business.getStateCode() == null
                    || business.getStateCode().isBlank()) {
                throw new IllegalArgumentException(
                        "Business state code is required for GST calculation"
                );
            }
        }

        BigDecimal gstRate = gstEnabled
                ? new BigDecimal("18.00")
                : ZERO;

        // 6. PLACE OF SUPPLY

        String placeOfSupply = request.getPlaceOfSupply();

        if (placeOfSupply == null || placeOfSupply.isBlank()) {
            placeOfSupply = customer.getState();
        }

        String supplyStateCode = request.getPlaceOfSupplyStateCode();

        if (supplyStateCode != null) {
            supplyStateCode = supplyStateCode.trim();
        }

        if (gstEnabled) {

            if (placeOfSupply == null || placeOfSupply.isBlank()) {
                throw new IllegalArgumentException(
                        "Place of supply is required when GST is enabled"
                );
            }

            if (supplyStateCode == null
                    || !supplyStateCode.matches("[0-9]{2}")) {
                throw new IllegalArgumentException(
                        "A valid two-digit place of supply state code is required"
                );
            }
        }

        // SAME STATE OR INTERSTATE

        boolean sameState = gstEnabled
                && business.getStateCode().trim().equals(supplyStateCode);

        // 7. INITIAL PAYMENT VALIDATION

        CustomerPaymentRequest initialPayment = request.getInitialPayment();

        BigDecimal initialPaymentAmount = ZERO;
        String initialPaymentMethod = null;

        if (initialPayment != null) {

            if (initialPayment.getAmount() == null) {
                throw new IllegalArgumentException(
                        "Initial payment amount is required"
                );
            }

            initialPaymentAmount = initialPayment.getAmount()
                    .setScale(2, RoundingMode.HALF_UP);

            if (initialPaymentAmount.compareTo(ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Initial payment must be greater than zero"
                );
            }

            initialPaymentMethod = normalizePaymentMethod(
                    initialPayment.getPaymentMethod()
            );
        }

        // 8. CREATE INVOICE ENTITY

        SalesInvoice invoice = new SalesInvoice();

        invoice.setInvoiceNumber(generateInvoiceNumber(invoiceDate));
        invoice.setInvoiceDate(invoiceDate);
        invoice.setPurchaseOrderNumber(request.getPurchaseOrderNumber());

        invoice.setCustomer(customer);
        invoice.setBusinessSettings(business);

        invoice.setPriceType(priceType);

        invoice.setGstEnabled(gstEnabled);
        invoice.setGstRate(gstRate);

        invoice.setPlaceOfSupply(placeOfSupply);
        invoice.setPlaceOfSupplyStateCode(supplyStateCode);

        invoice.setInvoiceNotes(request.getInvoiceNotes());
        invoice.setTermsAndConditions(request.getTermsAndConditions());

        // 9. CUSTOMER SNAPSHOT

        invoice.setCustomerName(customer.getShopName());
        invoice.setCustomerPhone(customer.getPhoneNumber());
        invoice.setCustomerAddress(customer.getAddress());
        invoice.setCustomerCity(customer.getCity());
        invoice.setCustomerDistrict(customer.getDistrict());
        invoice.setCustomerState(customer.getState());
        invoice.setCustomerPincode(customer.getPincode());
        invoice.setCustomerGstNumber(customer.getGstNumber());

        invoice.setCustomerStateCode(supplyStateCode);

        // 10. BUSINESS SNAPSHOT

        invoice.setBusinessName(business.getBusinessName());
        invoice.setBusinessAddress(business.getBusinessAddress());
        invoice.setBusinessCity(business.getCity());
        invoice.setBusinessDistrict(business.getDistrict());
        invoice.setBusinessState(business.getState());
        invoice.setBusinessStateCode(business.getStateCode());
        invoice.setBusinessPincode(business.getPincode());
        invoice.setBusinessPhone(business.getPhoneNumber());
        invoice.setBusinessEmail(business.getEmail());
        invoice.setBusinessGstNumber(business.getGstNumber());

        invoice.setBusinessRegistrationType(
                business.getGstRegistrationType()
        );

        invoice.setBusinessLogoUrl(business.getLogoUrl());

        // BANK SNAPSHOT

        invoice.setBankName(business.getBankName());
        invoice.setAccountHolderName(business.getAccountHolderName());
        invoice.setAccountNumber(business.getAccountNumber());
        invoice.setIfscCode(business.getIfscCode());
        invoice.setBranchName(business.getBranchName());
        invoice.setUpiId(business.getUpiId());

        invoice.setAuthorizedPersonName(
                business.getAuthorizedPersonName()
        );

        // 11. CALCULATE ITEMS

        List<SalesInvoiceItem> invoiceItems = new ArrayList<>();

        BigDecimal subtotal = ZERO;
        BigDecimal totalDiscount = ZERO;

        BigDecimal cgstAmount = ZERO;
        BigDecimal sgstAmount = ZERO;
        BigDecimal igstAmount = ZERO;
        BigDecimal totalTaxAmount = ZERO;

        for (SalesInvoiceItemRequest itemRequest : request.getItems()) {

            if (itemRequest == null || itemRequest.getProductId() == null) {
                throw new IllegalArgumentException(
                        "Product is required for every invoice item"
                );
            }

            Product product = productRepository.findById(
                    itemRequest.getProductId()
            ).orElseThrow(() ->
                    new EntityNotFoundException(
                            "Product not found: " + itemRequest.getProductId()
                    )
            );

            if (!Boolean.TRUE.equals(product.getStatus())) {
                throw new IllegalArgumentException(
                        "Product is inactive: " + product.getProductName()
                );
            }

            BigDecimal quantity = itemRequest.getQuantity();

            if (quantity == null
                    || quantity.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Product quantity must be greater than zero"
                );
            }

            // SELECT WHOLESALE OR RETAIL PRICE

            BigDecimal unitPrice;

            if ("WHOLESALE".equals(priceType)) {
                unitPrice = product.getWholesalePrice();
            } else {
                unitPrice = product.getRetailPrice();
            }

            if (unitPrice == null
                    || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Invalid product price: " + product.getProductName()
                );
            }

            unitPrice = unitPrice.setScale(2, RoundingMode.HALF_UP);

            // GROSS AMOUNT

            BigDecimal grossAmount = unitPrice
                    .multiply(quantity)
                    .setScale(2, RoundingMode.HALF_UP);

            // DISCOUNT

            BigDecimal discount = itemRequest.getDiscountAmount() != null
                    ? itemRequest.getDiscountAmount()
                    : ZERO;

            discount = discount.setScale(2, RoundingMode.HALF_UP);

            if (discount.compareTo(ZERO) < 0) {
                throw new IllegalArgumentException(
                        "Discount cannot be negative"
                );
            }

            if (discount.compareTo(grossAmount) > 0) {
                throw new IllegalArgumentException(
                        "Discount cannot exceed product amount"
                );
            }

            // TAXABLE AMOUNT

            BigDecimal taxableAmount = grossAmount
                    .subtract(discount)
                    .setScale(2, RoundingMode.HALF_UP);

            // DISCOUNT PERCENTAGE

            BigDecimal discountPercentage = ZERO;

            if (grossAmount.compareTo(ZERO) > 0) {
                discountPercentage = discount
                        .multiply(HUNDRED)
                        .divide(grossAmount, 2, RoundingMode.HALF_UP);
            }

            // ITEM-LEVEL GST CALCULATION

            BigDecimal itemCgst = ZERO;
            BigDecimal itemSgst = ZERO;
            BigDecimal itemIgst = ZERO;
            BigDecimal itemTotalTax = ZERO;

            if (gstEnabled) {

                if (sameState) {

                    itemCgst = taxableAmount
                            .multiply(CGST_RATE)
                            .divide(HUNDRED, 2, RoundingMode.HALF_UP);

                    itemSgst = taxableAmount
                            .multiply(SGST_RATE)
                            .divide(HUNDRED, 2, RoundingMode.HALF_UP);

                } else {

                    itemIgst = taxableAmount
                            .multiply(IGST_RATE)
                            .divide(HUNDRED, 2, RoundingMode.HALF_UP);
                }

                itemTotalTax = itemCgst
                        .add(itemSgst)
                        .add(itemIgst)
                        .setScale(2, RoundingMode.HALF_UP);
            }

            // ITEM LINE TOTAL INCLUDING GST

            BigDecimal itemLineTotal = taxableAmount
                    .add(itemTotalTax)
                    .setScale(2, RoundingMode.HALF_UP);

            // CREATE ITEM SNAPSHOT

            SalesInvoiceItem item = new SalesInvoiceItem();

            item.setProduct(product);
            item.setProductName(product.getProductName());
            item.setVariantName(product.getVariantName());
            item.setSku(product.getSku());
            item.setBrand(product.getBrand());

            item.setQuantity(quantity);
            item.setPriceType(priceType);
            item.setUnitPrice(unitPrice);

            item.setMrp(
                    product.getMrp() != null
                            ? product.getMrp().setScale(
                            2, RoundingMode.HALF_UP
                    )
                            : ZERO
            );

            item.setGstApplicable(gstEnabled);

            item.setDiscountAmount(discount);
            item.setDiscountPercentage(discountPercentage);
            item.setTaxableAmount(taxableAmount);

            item.setCgstAmount(itemCgst);
            item.setSgstAmount(itemSgst);
            item.setIgstAmount(itemIgst);
            item.setTotalTaxAmount(itemTotalTax);

            item.setLineTotal(itemLineTotal);

            invoiceItems.add(item);

            // ACCUMULATE INVOICE TOTALS

            subtotal = subtotal.add(grossAmount);
            totalDiscount = totalDiscount.add(discount);

            cgstAmount = cgstAmount.add(itemCgst);
            sgstAmount = sgstAmount.add(itemSgst);
            igstAmount = igstAmount.add(itemIgst);
            totalTaxAmount = totalTaxAmount.add(itemTotalTax);
        }

        // 12. TOTAL TAXABLE AMOUNT

        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        totalDiscount = totalDiscount.setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalTaxableAmount = subtotal
                .subtract(totalDiscount)
                .setScale(2, RoundingMode.HALF_UP);

        // 13. FINAL GST TOTALS

        cgstAmount = cgstAmount.setScale(2, RoundingMode.HALF_UP);
        sgstAmount = sgstAmount.setScale(2, RoundingMode.HALF_UP);
        igstAmount = igstAmount.setScale(2, RoundingMode.HALF_UP);
        totalTaxAmount = totalTaxAmount.setScale(2, RoundingMode.HALF_UP);

        // 14. GRAND TOTAL AND ROUND OFF

        BigDecimal amountBeforeRoundOff = totalTaxableAmount
                .add(totalTaxAmount)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal grandTotal = amountBeforeRoundOff
                .setScale(0, RoundingMode.HALF_UP)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal roundOff = grandTotal
                .subtract(amountBeforeRoundOff)
                .setScale(2, RoundingMode.HALF_UP);

        // 15. SET INVOICE TOTALS

        invoice.setSubtotal(subtotal);
        invoice.setTotalDiscount(totalDiscount);
        invoice.setTotalTaxableAmount(totalTaxableAmount);

        invoice.setCgstAmount(cgstAmount);
        invoice.setSgstAmount(sgstAmount);
        invoice.setIgstAmount(igstAmount);
        invoice.setTotalTaxAmount(totalTaxAmount);

        invoice.setRoundOff(roundOff);
        invoice.setGrandTotal(grandTotal);

        invoice.setTotalReturnedAmount(ZERO);
        invoice.setAdjustedGrandTotal(grandTotal);

        // PAYMENT SUMMARY

        invoice.setTotalPaid(ZERO);
        invoice.setBalanceDue(grandTotal);
        invoice.setPaymentStatus("UNPAID");
        invoice.setInvoiceStatus("CONFIRMED");

        // 16. VALIDATE INITIAL PAYMENT

        if (initialPayment != null
                && initialPaymentAmount.compareTo(grandTotal) > 0) {
            throw new IllegalArgumentException(
                    "Initial payment cannot exceed invoice total"
            );
        }

        // 17. SAVE INVOICE

        SalesInvoice savedInvoice = salesInvoiceRepository.save(invoice);

        // 18. SAVE INVOICE ITEMS

        for (SalesInvoiceItem item : invoiceItems) {
            item.setSalesInvoice(savedInvoice);
            salesInvoiceItemRepository.save(item);
        }

        // 19. SAVE INITIAL PAYMENT

        if (initialPayment != null) {

            CustomerPayment payment = new CustomerPayment();

            payment.setSalesInvoice(savedInvoice);
            payment.setAmount(initialPaymentAmount);

            payment.setPaymentDate(
                    initialPayment.getPaymentDate() != null
                            ? initialPayment.getPaymentDate()
                            : LocalDate.now()
            );

            payment.setPaymentMethod(initialPaymentMethod);

            payment.setTransactionReference(
                    initialPayment.getTransactionReference()
            );

            payment.setNotes(initialPayment.getNotes());
            payment.setPaymentStatus("COMPLETED");

            customerPaymentRepository.save(payment);

            BigDecimal balanceDue = grandTotal
                    .subtract(initialPaymentAmount)
                    .setScale(2, RoundingMode.HALF_UP);

            savedInvoice.setTotalPaid(initialPaymentAmount);
            savedInvoice.setBalanceDue(balanceDue);

            savedInvoice.setPaymentStatus(
                    balanceDue.compareTo(ZERO) == 0
                            ? "PAID"
                            : "PARTIALLY_PAID"
            );

            savedInvoice = salesInvoiceRepository.save(savedInvoice);
        }

        return mapToResponse(savedInvoice);
    }

    // =====================================================
    // GET INVOICE BY ID
    // =====================================================

    @Transactional(readOnly = true)
    public SalesInvoiceResponse getInvoiceById(Long invoiceId) {

        if (invoiceId == null || invoiceId <= 0) {
            throw new IllegalArgumentException("Invalid invoice ID");
        }

        SalesInvoice invoice = salesInvoiceRepository.findById(invoiceId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Invoice not found")
                );

        return mapToResponse(invoice);
    }

    // =====================================================
    // GET ALL SALES INVOICES
    // =====================================================

    @Transactional(readOnly = true)
    public List<SalesInvoiceResponse> getAllInvoices() {

        return salesInvoiceRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // =====================================================
    // GENERATE INVOICE NUMBER
    // FORMAT: VLX/2026/SA/00001
    // =====================================================

    private String generateInvoiceNumber(LocalDate invoiceDate) {

        /*
         * Lock invoice-number generation until this transaction completes.
         * This prevents two simultaneous invoice requests from generating
         * the same next number.
         */

        Session session = entityManager.unwrap(Session.class);

        session.doWork(connection -> {

            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT pg_advisory_xact_lock(?)"
            )) {
                statement.setLong(1, 20261224L);
                statement.execute();
            }
        });

        int year = invoiceDate.getYear();

        String prefix = "VLX/" + year + "/SA/";

        int nextNumber = salesInvoiceRepository
                .findTopByInvoiceNumberStartingWithOrderByInvoiceNumberDesc(
                        prefix
                )
                .map(existingInvoice -> {

                    String lastNumber = existingInvoice.getInvoiceNumber()
                            .substring(prefix.length());

                    try {
                        return Integer.parseInt(lastNumber) + 1;
                    } catch (NumberFormatException exception) {
                        throw new IllegalStateException(
                                "Invalid existing invoice number: "
                                        + existingInvoice.getInvoiceNumber(),
                                exception
                        );
                    }
                })
                .orElse(1);

        if (nextNumber > 99999) {
            throw new IllegalStateException(
                    "Invoice number limit reached for year " + year
            );
        }

        return prefix + String.format(Locale.ROOT, "%05d", nextNumber);
    }

    // =====================================================
    // NORMALIZE PAYMENT METHOD
    // =====================================================

    private String normalizePaymentMethod(String method) {

        if (method == null || method.isBlank()) {
            throw new IllegalArgumentException(
                    "Payment method is required"
            );
        }

        String paymentMethod = method.trim().toUpperCase(Locale.ROOT);

        if (!paymentMethod.equals("CASH")
                && !paymentMethod.equals("UPI")
                && !paymentMethod.equals("BANK_TRANSFER")) {

            throw new IllegalArgumentException(
                    "Payment method must be CASH, UPI or BANK_TRANSFER"
            );
        }

        return paymentMethod;
    }

    // =====================================================
    // MAP ENTITY TO RESPONSE
    // =====================================================

    private SalesInvoiceResponse mapToResponse(SalesInvoice invoice) {

        SalesInvoiceResponse response = new SalesInvoiceResponse();

        response.setId(invoice.getId());
        response.setInvoiceNumber(invoice.getInvoiceNumber());
        response.setInvoiceDate(invoice.getInvoiceDate());
        response.setPurchaseOrderNumber(invoice.getPurchaseOrderNumber());

        // CUSTOMER

        response.setCustomerId(
                invoice.getCustomer() != null
                        ? invoice.getCustomer().getId()
                        : null
        );

        response.setCustomerName(invoice.getCustomerName());
        response.setCustomerPhoneNumber(invoice.getCustomerPhone());
        response.setCustomerAddress(invoice.getCustomerAddress());
        response.setCustomerCity(invoice.getCustomerCity());
        response.setCustomerDistrict(invoice.getCustomerDistrict());
        response.setCustomerState(invoice.getCustomerState());
        response.setCustomerPincode(invoice.getCustomerPincode());
        response.setCustomerGstNumber(invoice.getCustomerGstNumber());
        response.setCustomerStateCode(invoice.getCustomerStateCode());

        // BUSINESS

        response.setBusinessSettingsId(
                invoice.getBusinessSettings() != null
                        ? invoice.getBusinessSettings().getId()
                        : null
        );

        response.setBusinessName(invoice.getBusinessName());
        response.setBusinessAddress(invoice.getBusinessAddress());
        response.setBusinessCity(invoice.getBusinessCity());
        response.setBusinessDistrict(invoice.getBusinessDistrict());
        response.setBusinessState(invoice.getBusinessState());
        response.setBusinessStateCode(invoice.getBusinessStateCode());
        response.setBusinessPincode(invoice.getBusinessPincode());
        response.setBusinessPhoneNumber(invoice.getBusinessPhone());
        response.setBusinessEmail(invoice.getBusinessEmail());
        response.setBusinessGstNumber(invoice.getBusinessGstNumber());

        response.setGstRegistrationType(
                invoice.getBusinessRegistrationType()
        );

        response.setBusinessLogoUrl(invoice.getBusinessLogoUrl());

        response.setBankName(invoice.getBankName());
        response.setAccountHolderName(invoice.getAccountHolderName());
        response.setAccountNumber(invoice.getAccountNumber());
        response.setIfscCode(invoice.getIfscCode());
        response.setBranchName(invoice.getBranchName());
        response.setUpiId(invoice.getUpiId());
        response.setAuthorizedPersonName(invoice.getAuthorizedPersonName());

        // GST

        response.setPriceType(invoice.getPriceType());
        response.setGstEnabled(invoice.getGstEnabled());
        response.setGstRate(invoice.getGstRate());
        response.setPlaceOfSupply(invoice.getPlaceOfSupply());

        response.setPlaceOfSupplyStateCode(
                invoice.getPlaceOfSupplyStateCode()
        );

        response.setTotalTaxableAmount(invoice.getTotalTaxableAmount());
        response.setCgstAmount(invoice.getCgstAmount());
        response.setSgstAmount(invoice.getSgstAmount());
        response.setIgstAmount(invoice.getIgstAmount());
        response.setTotalTaxAmount(invoice.getTotalTaxAmount());

        // TOTALS

        response.setSubtotal(invoice.getSubtotal());
        response.setTotalDiscount(invoice.getTotalDiscount());
        response.setRoundOff(invoice.getRoundOff());
        response.setGrandTotal(invoice.getGrandTotal());

        // RETURN TOTALS

        response.setTotalReturnedAmount(
                invoice.getTotalReturnedAmount() != null
                        ? invoice.getTotalReturnedAmount()
                        : ZERO
        );

        response.setAdjustedGrandTotal(
                invoice.getAdjustedGrandTotal() != null
                        ? invoice.getAdjustedGrandTotal()
                        : invoice.getGrandTotal()
        );

        // PAYMENT SUMMARY

        response.setTotalPaid(invoice.getTotalPaid());
        response.setBalanceDue(invoice.getBalanceDue());
        response.setPaymentStatus(invoice.getPaymentStatus());

        // STATUS AND NOTES

        response.setInvoiceStatus(invoice.getInvoiceStatus());
        response.setInvoiceNotes(invoice.getInvoiceNotes());
        response.setTermsAndConditions(invoice.getTermsAndConditions());

        // ITEMS

        List<SalesInvoiceItemResponse> itemResponses =
                salesInvoiceItemRepository
                        .findBySalesInvoiceIdOrderByIdAsc(invoice.getId())
                        .stream()
                        .map(this::mapItemToResponse)
                        .toList();

        response.setItems(itemResponses);

        // PAYMENTS

        List<CustomerPaymentResponse> paymentResponses =
                customerPaymentRepository
                        .findBySalesInvoiceIdOrderByPaymentDateDesc(
                                invoice.getId()
                        )
                        .stream()
                        .map(this::mapPaymentToResponse)
                        .toList();

        response.setPayments(paymentResponses);

        response.setCreatedAt(invoice.getCreatedAt());
        response.setUpdatedAt(invoice.getUpdatedAt());

        return response;
    }

    // =====================================================
    // MAP INVOICE ITEM
    // =====================================================

    private SalesInvoiceItemResponse mapItemToResponse(
            SalesInvoiceItem item
    ) {

        SalesInvoiceItemResponse response =
                new SalesInvoiceItemResponse();

        response.setId(item.getId());

        response.setProductId(
                item.getProduct() != null
                        ? item.getProduct().getId()
                        : null
        );

        response.setProductName(item.getProductName());
        response.setVariantName(item.getVariantName());
        response.setSku(item.getSku());
        response.setBrand(item.getBrand());

        response.setQuantity(item.getQuantity());
        response.setGstApplicable(item.getGstApplicable());

        response.setPriceType(item.getPriceType());

        response.setUnitPrice(item.getUnitPrice());
        response.setMrp(item.getMrp());

        response.setDiscountAmount(item.getDiscountAmount());
        response.setDiscountPercentage(item.getDiscountPercentage());

        response.setTaxableAmount(item.getTaxableAmount());

        response.setCgstAmount(item.getCgstAmount());
        response.setSgstAmount(item.getSgstAmount());
        response.setIgstAmount(item.getIgstAmount());
        response.setTotalTaxAmount(item.getTotalTaxAmount());

        response.setLineTotal(item.getLineTotal());

        return response;
    }

    // =====================================================
    // MAP CUSTOMER PAYMENT
    // =====================================================

    private CustomerPaymentResponse mapPaymentToResponse(
            CustomerPayment payment
    ) {

        CustomerPaymentResponse response =
                new CustomerPaymentResponse();

        response.setId(payment.getId());

        response.setSalesInvoiceId(
                payment.getSalesInvoice().getId()
        );

        response.setInvoiceNumber(
                payment.getSalesInvoice().getInvoiceNumber()
        );

        response.setAmount(payment.getAmount());
        response.setPaymentDate(payment.getPaymentDate());
        response.setPaymentMethod(payment.getPaymentMethod());

        response.setTransactionReference(
                payment.getTransactionReference()
        );

        response.setNotes(payment.getNotes());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setCreatedAt(payment.getCreatedAt());
        response.setUpdatedAt(payment.getUpdatedAt());

        return response;
    }
}
