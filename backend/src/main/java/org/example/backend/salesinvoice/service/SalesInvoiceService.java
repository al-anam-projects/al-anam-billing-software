
package org.example.backend.salesinvoice.service;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;


import org.example.backend.bussinessSetings.entity.BusinessSettings;
import org.example.backend.bussinessSetings.repo.BusinessSettingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

import java.security.SecureRandom;

import java.time.LocalDate;
import java.time.Month;
import java.time.LocalDateTime;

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

    private static final BigDecimal GST_RATE =
            new BigDecimal("18.00");

    private static final BigDecimal CGST_RATE =
            new BigDecimal("9.00");

    private static final BigDecimal SGST_RATE =
            new BigDecimal("9.00");

    private static final BigDecimal IGST_RATE =
            new BigDecimal("18.00");

    private static final BigDecimal ZERO =
            BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    private static final SecureRandom RANDOM = new SecureRandom();


    // =====================================================
    // CREATE SALES INVOICE
    // =====================================================

    public SalesInvoiceResponse createInvoice(SalesInvoiceRequest request) {

        // 1. VALIDATE PRICE TYPE

        String priceType = request.getPriceType()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!priceType.equals("WHOLESALE")
                && !priceType.equals("RETAIL")) {

            throw new IllegalArgumentException(
                    "Price type must be WHOLESALE or RETAIL"
            );
        }


        // 2. FETCH CUSTOMER

        Customer customer = customerRepository.findById(
                request.getCustomerId()
        ).orElseThrow(() ->
                new EntityNotFoundException("Customer not found")
        );


        // 3. FETCH ACTIVE BUSINESS SETTINGS

        BusinessSettings business = businessSettingsRepository
                .findFirstByStatusTrue()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Active business settings not found"
                        )
                );


        // 4. INVOICE DATE

        LocalDate invoiceDate = request.getInvoiceDate() != null
                ? request.getInvoiceDate()
                : LocalDate.now();


        // 5. GST CONFIGURATION

        boolean gstEnabled = Boolean.TRUE.equals(
                request.getGstEnabled()
        );

        if (gstEnabled
                && !"REGULAR".equalsIgnoreCase(
                business.getGstRegistrationType()
        )) {

            throw new IllegalArgumentException(
                    "GST can only be applied using a regular GST registration"
            );
        }

        BigDecimal gstRate = gstEnabled
                ? GST_RATE
                : ZERO;


        // 6. CREATE INVOICE ENTITY

        SalesInvoice invoice = new SalesInvoice();

        invoice.setInvoiceNumber(generateInvoiceNumber(invoiceDate));

        invoice.setInvoiceDate(invoiceDate);

        invoice.setPurchaseOrderNumber(
                request.getPurchaseOrderNumber()
        );

        invoice.setCustomer(customer);

        invoice.setBusinessSettings(business);

        invoice.setPriceType(priceType);

        invoice.setGstEnabled(gstEnabled);

        invoice.setGstRate(gstRate);

        invoice.setInvoiceNotes(request.getInvoiceNotes());

        invoice.setTermsAndConditions(
                request.getTermsAndConditions()
        );


        // 7. CUSTOMER SNAPSHOT

        invoice.setCustomerName(customer.getShopName());

        invoice.setCustomerPhoneNumber(
                customer.getPhoneNumber()
        );

        invoice.setCustomerAddress(customer.getAddress());

        invoice.setCustomerCity(customer.getCity());

        invoice.setCustomerDistrict(customer.getDistrict());

        invoice.setCustomerState(customer.getState());

        invoice.setCustomerPincode(customer.getPincode());

        invoice.setCustomerGstNumber(customer.getGstNumber());


        // 8. BUSINESS SNAPSHOT

        invoice.setBusinessName(business.getBusinessName());

        invoice.setBusinessAddress(business.getBusinessAddress());

        invoice.setBusinessCity(business.getCity());

        invoice.setBusinessDistrict(business.getDistrict());

        invoice.setBusinessState(business.getState());

        invoice.setBusinessStateCode(business.getStateCode());

        invoice.setBusinessPincode(business.getPincode());

        invoice.setBusinessPhoneNumber(business.getPhoneNumber());

        invoice.setBusinessEmail(business.getEmail());

        invoice.setBusinessGstNumber(business.getGstNumber());

        invoice.setGstRegistrationType(
                business.getGstRegistrationType()
        );

        invoice.setBusinessLogoUrl(business.getLogoUrl());

        invoice.setBankName(business.getBankName());

        invoice.setAccountHolderName(
                business.getAccountHolderName()
        );

        invoice.setAccountNumber(business.getAccountNumber());

        invoice.setIfscCode(business.getIfscCode());

        invoice.setBranchName(business.getBranchName());

        invoice.setUpiId(business.getUpiId());

        invoice.setAuthorizedPersonName(
                business.getAuthorizedPersonName()
        );


        // 9. PLACE OF SUPPLY

        String placeOfSupply = request.getPlaceOfSupply();

        if (placeOfSupply == null || placeOfSupply.isBlank()) {
            placeOfSupply = customer.getState();
        }

        invoice.setPlaceOfSupply(placeOfSupply);

        String supplyStateCode =
                request.getPlaceOfSupplyStateCode();

        invoice.setPlaceOfSupplyStateCode(supplyStateCode);


        // 10. CALCULATE INVOICE ITEMS

        List<SalesInvoiceItem> invoiceItems = new ArrayList<>();

        BigDecimal subtotal = ZERO;

        BigDecimal totalDiscount = ZERO;

        for (SalesInvoiceItemRequest itemRequest : request.getItems()) {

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


            // SELECT PRODUCT PRICE FROM DATABASE

            BigDecimal unitPrice;

            if ("WHOLESALE".equals(priceType)) {
                unitPrice = product.getWholesalePrice();
            } else {
                unitPrice = product.getRetailPrice();
            }

            if (unitPrice == null
                    || unitPrice.compareTo(BigDecimal.ZERO) < 0) {

                throw new IllegalArgumentException(
                        "Invalid product price: " + product.getProductName()
                );
            }


            // CALCULATE LINE AMOUNT

            BigDecimal grossAmount = unitPrice
                    .multiply(quantity)
                    .setScale(2, RoundingMode.HALF_UP);


            // DISCOUNT IS THE TOTAL DISCOUNT FOR THIS LINE

            BigDecimal discount = itemRequest.getDiscountAmount() != null
                    ? itemRequest.getDiscountAmount()
                    : ZERO;

            discount = discount.setScale(2, RoundingMode.HALF_UP);

            if (discount.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "Discount cannot be negative"
                );
            }

            if (discount.compareTo(grossAmount) > 0) {
                throw new IllegalArgumentException(
                        "Discount cannot exceed product amount"
                );
            }


            BigDecimal taxableAmount = grossAmount
                    .subtract(discount)
                    .setScale(2, RoundingMode.HALF_UP);


            BigDecimal discountPercentage = BigDecimal.ZERO;

            if (grossAmount.compareTo(BigDecimal.ZERO) > 0) {

                discountPercentage = discount
                        .multiply(new BigDecimal("100"))
                        .divide(grossAmount, 2, RoundingMode.HALF_UP);
            }


            // CREATE INVOICE ITEM SNAPSHOT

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
                            ? product.getMrp()
                            : ZERO
            );

            item.setDiscountAmount(discount);

            item.setDiscountPercentage(discountPercentage);

            item.setTaxableAmount(taxableAmount);

            item.setLineTotal(taxableAmount);

            invoiceItems.add(item);


            subtotal = subtotal.add(grossAmount);

            totalDiscount = totalDiscount.add(discount);
        }


        // 11. TOTAL TAXABLE AMOUNT

        BigDecimal totalTaxableAmount = subtotal
                .subtract(totalDiscount)
                .setScale(2, RoundingMode.HALF_UP);


        // 12. GST CALCULATION

        BigDecimal cgstAmount = ZERO;

        BigDecimal sgstAmount = ZERO;

        BigDecimal igstAmount = ZERO;

        BigDecimal totalTaxAmount = ZERO;

        if (gstEnabled) {

            if (supplyStateCode == null
                    || supplyStateCode.isBlank()) {

                throw new IllegalArgumentException(
                        "Place of supply state code is required when GST is enabled"
                );
            }

            boolean sameState = business.getStateCode() != null
                    && business.getStateCode().equalsIgnoreCase(
                    supplyStateCode
            );

            if (sameState) {

                cgstAmount = totalTaxableAmount
                        .multiply(CGST_RATE)
                        .divide(new BigDecimal("100"), 2,
                                RoundingMode.HALF_UP);

                sgstAmount = totalTaxableAmount
                        .multiply(SGST_RATE)
                        .divide(new BigDecimal("100"), 2,
                                RoundingMode.HALF_UP);

            } else {

                igstAmount = totalTaxableAmount
                        .multiply(IGST_RATE)
                        .divide(new BigDecimal("100"), 2,
                                RoundingMode.HALF_UP);
            }

            totalTaxAmount = cgstAmount
                    .add(sgstAmount)
                    .add(igstAmount);
        }


        // 13. GRAND TOTAL AND ROUND OFF

        BigDecimal amountBeforeRoundOff = totalTaxableAmount
                .add(totalTaxAmount);

        BigDecimal grandTotal = amountBeforeRoundOff
                .setScale(0, RoundingMode.HALF_UP)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal roundOff = grandTotal
                .subtract(amountBeforeRoundOff)
                .setScale(2, RoundingMode.HALF_UP);


        // 14. SET INVOICE TOTALS

        invoice.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));

        invoice.setTotalDiscount(
                totalDiscount.setScale(2, RoundingMode.HALF_UP)
        );

        invoice.setTotalTaxableAmount(totalTaxableAmount);

        invoice.setCgstAmount(cgstAmount);

        invoice.setSgstAmount(sgstAmount);

        invoice.setIgstAmount(igstAmount);

        invoice.setTotalTaxAmount(totalTaxAmount);

        invoice.setRoundOff(roundOff);

        invoice.setGrandTotal(grandTotal);

        invoice.setTotalPaid(ZERO);

        invoice.setBalanceDue(grandTotal);

        invoice.setPaymentStatus("UNPAID");

        invoice.setInvoiceStatus("CONFIRMED");


        // 15. SAVE INVOICE

        SalesInvoice savedInvoice =
                salesInvoiceRepository.save(invoice);


        // 16. SAVE INVOICE ITEMS

        for (SalesInvoiceItem item : invoiceItems) {

            item.setSalesInvoice(savedInvoice);

            salesInvoiceItemRepository.save(item);
        }


        // 17. INITIAL PAYMENT

        CustomerPaymentRequest initialPayment =
                request.getInitialPayment();

        if (initialPayment != null
                && initialPayment.getAmount() != null) {

            BigDecimal paymentAmount =
                    initialPayment.getAmount()
                            .setScale(2, RoundingMode.HALF_UP);

            if (paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Initial payment must be greater than zero"
                );
            }

            if (paymentAmount.compareTo(grandTotal) > 0) {
                throw new IllegalArgumentException(
                        "Initial payment cannot exceed invoice total"
                );
            }

            CustomerPayment payment = new CustomerPayment();

            payment.setSalesInvoice(savedInvoice);

            payment.setAmount(paymentAmount);

            payment.setPaymentDate(
                    initialPayment.getPaymentDate() != null
                            ? initialPayment.getPaymentDate()
                            : LocalDate.now()
            );

            payment.setPaymentMethod(
                    initialPayment.getPaymentMethod()
            );

            payment.setTransactionReference(
                    initialPayment.getTransactionReference()
            );

            payment.setNotes(initialPayment.getNotes());

            payment.setPaymentStatus("COMPLETED");

            customerPaymentRepository.save(payment);


            // UPDATE INVOICE PAYMENT SUMMARY

            BigDecimal balanceDue = grandTotal
                    .subtract(paymentAmount)
                    .setScale(2, RoundingMode.HALF_UP);

            savedInvoice.setTotalPaid(paymentAmount);

            savedInvoice.setBalanceDue(balanceDue);

            if (balanceDue.compareTo(BigDecimal.ZERO) == 0) {
                savedInvoice.setPaymentStatus("PAID");
            } else {
                savedInvoice.setPaymentStatus("PARTIALLY_PAID");
            }

            savedInvoice = salesInvoiceRepository.save(savedInvoice);
        }


        // 18. RETURN COMPLETE INVOICE

        return mapToResponse(savedInvoice);
    }


    // =====================================================
    // GET INVOICE BY ID
    // =====================================================

    @Transactional(readOnly = true)
    public SalesInvoiceResponse getInvoiceById(Long invoiceId) {

        SalesInvoice invoice = salesInvoiceRepository.findById(
                invoiceId
        ).orElseThrow(() ->
                new EntityNotFoundException("Invoice not found")
        );

        return mapToResponse(invoice);
    }


    // =====================================================
    // GENERATE INVOICE NUMBER
    // FORMAT: VYLUX-26-27-583921
    // =====================================================

    private String generateInvoiceNumber(LocalDate invoiceDate) {

        int year = invoiceDate.getYear();

        int financialYearStart;
        int financialYearEnd;

        if (invoiceDate.getMonthValue() >= 4) {

            financialYearStart = year;
            financialYearEnd = year + 1;

        } else {

            financialYearStart = year - 1;
            financialYearEnd = year;
        }

        String financialYear =
                String.format(
                        "%02d-%02d",
                        financialYearStart % 100,
                        financialYearEnd % 100
                );

        for (int attempt = 0; attempt < 100; attempt++) {

            int randomNumber = 100000 + RANDOM.nextInt(900000);

            String invoiceNumber =
                    "VYLUX-" + financialYear + "-" + randomNumber;

            if (!salesInvoiceRepository.existsByInvoiceNumber(
                    invoiceNumber
            )) {
                return invoiceNumber;
            }
        }

        throw new IllegalStateException(
                "Unable to generate a unique invoice number"
        );
    }


    // =====================================================
    // MAP ENTITY TO RESPONSE
    // =====================================================

    private SalesInvoiceResponse mapToResponse(SalesInvoice invoice) {

        SalesInvoiceResponse response = new SalesInvoiceResponse();

        response.setId(invoice.getId());

        response.setInvoiceNumber(invoice.getInvoiceNumber());

        response.setInvoiceDate(invoice.getInvoiceDate());

        response.setPurchaseOrderNumber(
                invoice.getPurchaseOrderNumber()
        );


        // CUSTOMER

        response.setCustomerId(invoice.getCustomer().getId());

        response.setCustomerName(invoice.getCustomerName());

        response.setCustomerPhoneNumber(
                invoice.getCustomerPhoneNumber()
        );

        response.setCustomerAddress(invoice.getCustomerAddress());

        response.setCustomerCity(invoice.getCustomerCity());

        response.setCustomerDistrict(invoice.getCustomerDistrict());

        response.setCustomerState(invoice.getCustomerState());

        response.setCustomerPincode(invoice.getCustomerPincode());

        response.setCustomerGstNumber(invoice.getCustomerGstNumber());


        // BUSINESS

        response.setBusinessSettingsId(
                invoice.getBusinessSettings().getId()
        );

        response.setBusinessName(invoice.getBusinessName());

        response.setBusinessAddress(invoice.getBusinessAddress());

        response.setBusinessCity(invoice.getBusinessCity());

        response.setBusinessDistrict(invoice.getBusinessDistrict());

        response.setBusinessState(invoice.getBusinessState());

        response.setBusinessStateCode(invoice.getBusinessStateCode());

        response.setBusinessPincode(invoice.getBusinessPincode());

        response.setBusinessPhoneNumber(
                invoice.getBusinessPhoneNumber()
        );

        response.setBusinessEmail(invoice.getBusinessEmail());

        response.setBusinessGstNumber(invoice.getBusinessGstNumber());

        response.setGstRegistrationType(
                invoice.getGstRegistrationType()
        );

        response.setBusinessLogoUrl(invoice.getBusinessLogoUrl());

        response.setBankName(invoice.getBankName());

        response.setAccountHolderName(invoice.getAccountHolderName());

        response.setAccountNumber(invoice.getAccountNumber());

        response.setIfscCode(invoice.getIfscCode());

        response.setBranchName(invoice.getBranchName());

        response.setUpiId(invoice.getUpiId());

        response.setAuthorizedPersonName(
                invoice.getAuthorizedPersonName()
        );


        // GST

        response.setPriceType(invoice.getPriceType());

        response.setGstEnabled(invoice.getGstEnabled());

        response.setGstRate(invoice.getGstRate());

        response.setPlaceOfSupply(invoice.getPlaceOfSupply());

        response.setPlaceOfSupplyStateCode(
                invoice.getPlaceOfSupplyStateCode()
        );

        response.setTotalTaxableAmount(
                invoice.getTotalTaxableAmount()
        );

        response.setCgstAmount(invoice.getCgstAmount());

        response.setSgstAmount(invoice.getSgstAmount());

        response.setIgstAmount(invoice.getIgstAmount());

        response.setTotalTaxAmount(invoice.getTotalTaxAmount());


        // TOTALS

        response.setSubtotal(invoice.getSubtotal());

        response.setTotalDiscount(invoice.getTotalDiscount());

        response.setRoundOff(invoice.getRoundOff());

        response.setGrandTotal(invoice.getGrandTotal());


        // PAYMENT SUMMARY

        response.setTotalPaid(invoice.getTotalPaid());

        response.setBalanceDue(invoice.getBalanceDue());

        response.setPaymentStatus(invoice.getPaymentStatus());


        // STATUS AND NOTES

        response.setInvoiceStatus(invoice.getInvoiceStatus());

        response.setInvoiceNotes(invoice.getInvoiceNotes());

        response.setTermsAndConditions(
                invoice.getTermsAndConditions()
        );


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

        response.setProductId(item.getProduct().getId());

        response.setProductName(item.getProductName());

        response.setVariantName(item.getVariantName());

        response.setSku(item.getSku());

        response.setBrand(item.getBrand());

        response.setQuantity(item.getQuantity());

        response.setPriceType(item.getPriceType());

        response.setUnitPrice(item.getUnitPrice());

        response.setMrp(item.getMrp());

        response.setDiscountAmount(item.getDiscountAmount());

        response.setDiscountPercentage(
                item.getDiscountPercentage()
        );

        response.setTaxableAmount(item.getTaxableAmount());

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
