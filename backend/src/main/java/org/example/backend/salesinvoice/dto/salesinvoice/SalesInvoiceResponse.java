
package org.example.backend.salesinvoice.dto.salesinvoice;

import lombok.Getter;
import lombok.Setter;

import org.example.backend.salesinvoice.dto.customerpayment.CustomerPaymentResponse;
import org.example.backend.salesinvoice.dto.salesinvoiceitem.SalesInvoiceItemResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class SalesInvoiceResponse {

    private Long id;

    private String invoiceNumber;
    private LocalDate invoiceDate;
    private String purchaseOrderNumber;

    // CUSTOMER DETAILS
    private Long customerId;
    private String customerName;
    private String customerPhoneNumber;
    private String customerAddress;
    private String customerCity;
    private String customerDistrict;
    private String customerState;
    private String customerPincode;
    private String customerGstNumber;
    private String customerStateCode;

    // BUSINESS DETAILS
    private Long businessSettingsId;
    private String businessName;
    private String businessAddress;
    private String businessCity;
    private String businessDistrict;
    private String businessState;
    private String businessStateCode;
    private String businessPincode;
    private String businessPhoneNumber;
    private String businessEmail;
    private String businessGstNumber;
    private String gstRegistrationType;
    private String businessLogoUrl;

    private String bankName;
    private String accountHolderName;
    private String accountNumber;
    private String ifscCode;
    private String branchName;
    private String upiId;
    private String authorizedPersonName;

    // PRICE AND GST
    private String priceType;

    private Boolean gstEnabled;
    private BigDecimal gstRate;

    private String placeOfSupply;
    private String placeOfSupplyStateCode;

    private BigDecimal totalTaxableAmount;

    private BigDecimal cgstAmount;
    private BigDecimal sgstAmount;
    private BigDecimal igstAmount;
    private BigDecimal totalTaxAmount;

    // ORIGINAL INVOICE TOTALS
    private BigDecimal subtotal;
    private BigDecimal totalDiscount;
    private BigDecimal roundOff;
    private BigDecimal grandTotal;

    // RETURN SUMMARY
    private BigDecimal totalReturnedAmount;
    private BigDecimal adjustedGrandTotal;

    // PAYMENT SUMMARY
    private BigDecimal totalPaid;
    private BigDecimal balanceDue;
    private String paymentStatus;

    // INVOICE STATUS
    private String invoiceStatus;

    // NOTES
    private String invoiceNotes;
    private String termsAndConditions;

    // ITEMS AND PAYMENTS
    private List<SalesInvoiceItemResponse> items;
    private List<CustomerPaymentResponse> payments;

    // TIMESTAMPS
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
