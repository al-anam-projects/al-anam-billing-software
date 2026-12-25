
package org.example.backend.quotation.service;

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

import org.example.backend.quotation.entity.Quotation;
import org.example.backend.quotation.entity.QuotationItem;

import org.example.backend.quotation.repo.QuotationRepository;
import org.example.backend.quotation.repo.QuotationItemRepository;

import org.example.backend.quotation.dto.quotation.QuotationRequest;
import org.example.backend.quotation.dto.quotation.QuotationResponse;

import org.example.backend.quotation.dto.quotationitem.QuotationItemRequest;
import org.example.backend.quotation.dto.quotationitem.QuotationItemResponse;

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
public class QuotationService {

    private final QuotationRepository quotationRepository;
    private final QuotationItemRepository quotationItemRepository;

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
    // CREATE QUOTATION
    // =====================================================

    public QuotationResponse createQuotation(QuotationRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Quotation request is required");
        }

        if (request.getCustomerId() == null) {
            throw new IllegalArgumentException("Customer is required");
        }

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one quotation item is required"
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


        // 4. QUOTATION DATE

        LocalDate quotationDate = request.getQuotationDate() != null
                ? request.getQuotationDate()
                : LocalDate.now();


        // 5. VALIDITY DATE

        LocalDate validUntil = request.getValidUntil();

        if (validUntil != null && validUntil.isBefore(quotationDate)) {
            throw new IllegalArgumentException(
                    "Quotation validity date cannot be before quotation date"
            );
        }


        // 6. GST CONFIGURATION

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


        // 7. PLACE OF SUPPLY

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


        // 8. SAME STATE OR INTERSTATE

        boolean sameState = gstEnabled
                && business.getStateCode().trim().equals(supplyStateCode);


        // 9. CREATE QUOTATION ENTITY

        Quotation quotation = new Quotation();

        quotation.setQuotationNumber(
                generateQuotationNumber(quotationDate)
        );

        quotation.setQuotationDate(quotationDate);
        quotation.setValidUntil(validUntil);

        quotation.setPurchaseOrderNumber(
                request.getPurchaseOrderNumber()
        );

        quotation.setCustomer(customer);
        quotation.setBusinessSettings(business);

        quotation.setPriceType(priceType);

        quotation.setGstEnabled(gstEnabled);
        quotation.setGstRate(gstRate);

        quotation.setPlaceOfSupply(placeOfSupply);
        quotation.setPlaceOfSupplyStateCode(supplyStateCode);

        quotation.setQuotationNotes(request.getQuotationNotes());
        quotation.setTermsAndConditions(request.getTermsAndConditions());


        // 10. CUSTOMER SNAPSHOT

        quotation.setCustomerName(customer.getShopName());
        quotation.setCustomerPhone(customer.getPhoneNumber());
        quotation.setCustomerAddress(customer.getAddress());
        quotation.setCustomerCity(customer.getCity());
        quotation.setCustomerDistrict(customer.getDistrict());
        quotation.setCustomerState(customer.getState());
        quotation.setCustomerPincode(customer.getPincode());
        quotation.setCustomerGstNumber(customer.getGstNumber());

        quotation.setCustomerStateCode(supplyStateCode);


        // 11. BUSINESS SNAPSHOT

        quotation.setBusinessName(business.getBusinessName());
        quotation.setBusinessAddress(business.getBusinessAddress());
        quotation.setBusinessCity(business.getCity());
        quotation.setBusinessDistrict(business.getDistrict());
        quotation.setBusinessState(business.getState());
        quotation.setBusinessStateCode(business.getStateCode());
        quotation.setBusinessPincode(business.getPincode());
        quotation.setBusinessPhone(business.getPhoneNumber());
        quotation.setBusinessEmail(business.getEmail());
        quotation.setBusinessGstNumber(business.getGstNumber());

        quotation.setBusinessRegistrationType(
                business.getGstRegistrationType()
        );

        quotation.setBusinessLogoUrl(business.getLogoUrl());


        // BANK SNAPSHOT

        quotation.setBankName(business.getBankName());
        quotation.setAccountHolderName(business.getAccountHolderName());
        quotation.setAccountNumber(business.getAccountNumber());
        quotation.setIfscCode(business.getIfscCode());
        quotation.setBranchName(business.getBranchName());
        quotation.setUpiId(business.getUpiId());

        quotation.setAuthorizedPersonName(
                business.getAuthorizedPersonName()
        );


        // 12. CALCULATE QUOTATION ITEMS

        List<QuotationItem> quotationItems = new ArrayList<>();

        BigDecimal subtotal = ZERO;
        BigDecimal totalDiscount = ZERO;

        BigDecimal cgstAmount = ZERO;
        BigDecimal sgstAmount = ZERO;
        BigDecimal igstAmount = ZERO;
        BigDecimal totalTaxAmount = ZERO;


        for (QuotationItemRequest itemRequest : request.getItems()) {

            if (itemRequest == null || itemRequest.getProductId() == null) {
                throw new IllegalArgumentException(
                        "Product is required for every quotation item"
                );
            }


            // FIND PRODUCT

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


            // QUANTITY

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


            // ITEM GST CALCULATION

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


            // ITEM LINE TOTAL

            BigDecimal itemLineTotal = taxableAmount
                    .add(itemTotalTax)
                    .setScale(2, RoundingMode.HALF_UP);


            // CREATE ITEM SNAPSHOT

            QuotationItem item = new QuotationItem();

            item.setQuotation(quotation);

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

            quotationItems.add(item);


            // ACCUMULATE TOTALS

            subtotal = subtotal.add(grossAmount);
            totalDiscount = totalDiscount.add(discount);

            cgstAmount = cgstAmount.add(itemCgst);
            sgstAmount = sgstAmount.add(itemSgst);
            igstAmount = igstAmount.add(itemIgst);
            totalTaxAmount = totalTaxAmount.add(itemTotalTax);
        }


        // 13. TOTAL TAXABLE AMOUNT

        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);

        totalDiscount = totalDiscount.setScale(
                2, RoundingMode.HALF_UP
        );

        BigDecimal totalTaxableAmount = subtotal
                .subtract(totalDiscount)
                .setScale(2, RoundingMode.HALF_UP);


        // 14. FINAL GST TOTALS

        cgstAmount = cgstAmount.setScale(2, RoundingMode.HALF_UP);
        sgstAmount = sgstAmount.setScale(2, RoundingMode.HALF_UP);
        igstAmount = igstAmount.setScale(2, RoundingMode.HALF_UP);

        totalTaxAmount = totalTaxAmount.setScale(
                2, RoundingMode.HALF_UP
        );


        // 15. GRAND TOTAL AND ROUND OFF

        BigDecimal amountBeforeRoundOff = totalTaxableAmount
                .add(totalTaxAmount)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal grandTotal = amountBeforeRoundOff
                .setScale(0, RoundingMode.HALF_UP)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal roundOff = grandTotal
                .subtract(amountBeforeRoundOff)
                .setScale(2, RoundingMode.HALF_UP);


        // 16. SET QUOTATION TOTALS

        quotation.setSubtotal(subtotal);
        quotation.setTotalDiscount(totalDiscount);
        quotation.setTotalTaxableAmount(totalTaxableAmount);

        quotation.setCgstAmount(cgstAmount);
        quotation.setSgstAmount(sgstAmount);
        quotation.setIgstAmount(igstAmount);
        quotation.setTotalTaxAmount(totalTaxAmount);

        quotation.setRoundOff(roundOff);
        quotation.setGrandTotal(grandTotal);


        // 17. INITIAL QUOTATION STATUS

        quotation.setQuotationStatus("DRAFT");
        quotation.setConvertedToInvoice(false);
        quotation.setSalesInvoiceId(null);
        quotation.setConvertedAt(null);


        // 18. SAVE QUOTATION

        Quotation savedQuotation = quotationRepository.save(quotation);


        // 19. SAVE QUOTATION ITEMS

        for (QuotationItem item : quotationItems) {
            item.setQuotation(savedQuotation);
            quotationItemRepository.save(item);
        }


        // IMPORTANT:
        // No stock deduction.
        // No customer payment.
        // No customer balance update.
        // No sales invoice creation.

        return mapToResponse(savedQuotation);
    }


    // =====================================================
    // GET QUOTATION BY ID
    // =====================================================

    @Transactional(readOnly = true)
    public QuotationResponse getQuotationById(Long quotationId) {

        if (quotationId == null || quotationId <= 0) {
            throw new IllegalArgumentException("Invalid quotation ID");
        }

        Quotation quotation = quotationRepository.findById(quotationId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Quotation not found")
                );

        return mapToResponse(quotation);
    }


    // =====================================================
    // GET ALL QUOTATIONS
    // =====================================================

    @Transactional(readOnly = true)
    public List<QuotationResponse> getAllQuotations() {

        return quotationRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    // =====================================================
    // GENERATE QUOTATION NUMBER
    // FORMAT: VLX/2026/QT/00001
    // =====================================================

    private String generateQuotationNumber(LocalDate quotationDate) {

        /*
         * Use a separate PostgreSQL advisory lock for quotations.
         * This keeps quotation numbering independent of invoice numbering.
         */

        Session session = entityManager.unwrap(Session.class);

        session.doWork(connection -> {

            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT pg_advisory_xact_lock(?)"
            )) {

                statement.setLong(1, 20261225L);
                statement.execute();
            }
        });


        int year = quotationDate.getYear();

        String prefix = "VLX/" + year + "/QT/";


        int nextNumber = quotationRepository
                .findTopByQuotationNumberStartingWithOrderByQuotationNumberDesc(
                        prefix
                )
                .map(existingQuotation -> {

                    String lastNumber = existingQuotation
                            .getQuotationNumber()
                            .substring(prefix.length());

                    try {
                        return Integer.parseInt(lastNumber) + 1;

                    } catch (NumberFormatException exception) {

                        throw new IllegalStateException(
                                "Invalid existing quotation number: "
                                        + existingQuotation.getQuotationNumber(),
                                exception
                        );
                    }
                })
                .orElse(1);


        if (nextNumber > 99999) {
            throw new IllegalStateException(
                    "Quotation number limit reached for year " + year
            );
        }

        return prefix + String.format(Locale.ROOT, "%05d", nextNumber);
    }


    // =====================================================
    // MAP QUOTATION ENTITY TO RESPONSE
    // =====================================================

    private QuotationResponse mapToResponse(Quotation quotation) {

        QuotationResponse response = new QuotationResponse();

        response.setId(quotation.getId());

        response.setQuotationNumber(quotation.getQuotationNumber());
        response.setQuotationDate(quotation.getQuotationDate());
        response.setValidUntil(quotation.getValidUntil());

        response.setPurchaseOrderNumber(
                quotation.getPurchaseOrderNumber()
        );


        // CUSTOMER

        response.setCustomerId(
                quotation.getCustomer() != null
                        ? quotation.getCustomer().getId()
                        : null
        );

        response.setCustomerName(quotation.getCustomerName());
        response.setCustomerPhone(quotation.getCustomerPhone());
        response.setCustomerAddress(quotation.getCustomerAddress());
        response.setCustomerCity(quotation.getCustomerCity());
        response.setCustomerDistrict(quotation.getCustomerDistrict());
        response.setCustomerState(quotation.getCustomerState());
        response.setCustomerPincode(quotation.getCustomerPincode());
        response.setCustomerGstNumber(quotation.getCustomerGstNumber());
        response.setCustomerStateCode(quotation.getCustomerStateCode());


        // BUSINESS

        response.setBusinessSettingsId(
                quotation.getBusinessSettings() != null
                        ? quotation.getBusinessSettings().getId()
                        : null
        );

        response.setBusinessName(quotation.getBusinessName());
        response.setBusinessAddress(quotation.getBusinessAddress());
        response.setBusinessCity(quotation.getBusinessCity());
        response.setBusinessDistrict(quotation.getBusinessDistrict());
        response.setBusinessState(quotation.getBusinessState());
        response.setBusinessStateCode(quotation.getBusinessStateCode());
        response.setBusinessPincode(quotation.getBusinessPincode());
        response.setBusinessPhone(quotation.getBusinessPhone());
        response.setBusinessEmail(quotation.getBusinessEmail());
        response.setBusinessGstNumber(quotation.getBusinessGstNumber());

        response.setBusinessRegistrationType(
                quotation.getBusinessRegistrationType()
        );

        response.setBusinessLogoUrl(quotation.getBusinessLogoUrl());


        // BANK

        response.setBankName(quotation.getBankName());
        response.setAccountHolderName(quotation.getAccountHolderName());
        response.setAccountNumber(quotation.getAccountNumber());
        response.setIfscCode(quotation.getIfscCode());
        response.setBranchName(quotation.getBranchName());
        response.setUpiId(quotation.getUpiId());

        response.setAuthorizedPersonName(
                quotation.getAuthorizedPersonName()
        );


        // PRICE AND GST

        response.setPriceType(quotation.getPriceType());
        response.setGstEnabled(quotation.getGstEnabled());
        response.setGstRate(quotation.getGstRate());

        response.setPlaceOfSupply(quotation.getPlaceOfSupply());

        response.setPlaceOfSupplyStateCode(
                quotation.getPlaceOfSupplyStateCode()
        );


        // TAXABLE AND GST TOTALS

        response.setTotalTaxableAmount(
                quotation.getTotalTaxableAmount()
        );

        response.setCgstAmount(quotation.getCgstAmount());
        response.setSgstAmount(quotation.getSgstAmount());
        response.setIgstAmount(quotation.getIgstAmount());
        response.setTotalTaxAmount(quotation.getTotalTaxAmount());


        // QUOTATION TOTALS

        response.setSubtotal(quotation.getSubtotal());
        response.setTotalDiscount(quotation.getTotalDiscount());
        response.setRoundOff(quotation.getRoundOff());
        response.setGrandTotal(quotation.getGrandTotal());


        // STATUS

        response.setQuotationStatus(quotation.getQuotationStatus());


        // CONVERSION DETAILS

        response.setConvertedToInvoice(
                quotation.getConvertedToInvoice()
        );

        response.setSalesInvoiceId(
                quotation.getSalesInvoiceId()
        );

        response.setConvertedAt(quotation.getConvertedAt());


        // NOTES

        response.setQuotationNotes(quotation.getQuotationNotes());

        response.setTermsAndConditions(
                quotation.getTermsAndConditions()
        );


        // ITEMS

        List<QuotationItemResponse> itemResponses =
                quotationItemRepository
                        .findByQuotationIdOrderByIdAsc(quotation.getId())
                        .stream()
                        .map(this::mapItemToResponse)
                        .toList();

        response.setItems(itemResponses);


        // TIMESTAMPS

        response.setCreatedAt(quotation.getCreatedAt());
        response.setUpdatedAt(quotation.getUpdatedAt());

        return response;
    }


    // =====================================================
    // MAP QUOTATION ITEM
    // =====================================================

    private QuotationItemResponse mapItemToResponse(
            QuotationItem item
    ) {

        QuotationItemResponse response = new QuotationItemResponse();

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

}
