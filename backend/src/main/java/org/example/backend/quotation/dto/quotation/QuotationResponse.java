
package org.example.backend.quotation.dto.quotation;

import lombok.Getter;
import lombok.Setter;

import org.example.backend.quotation.dto.quotationitem.QuotationItemResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class QuotationResponse {

    private Long id;


    // QUOTATION DETAILS

    private String quotationNumber;

    private LocalDate quotationDate;

    private LocalDate validUntil;

    private String purchaseOrderNumber;


    // CUSTOMER DETAILS

    private Long customerId;

    private String customerName;

    private String customerPhone;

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

    private String businessPhone;

    private String businessEmail;

    private String businessGstNumber;

    private String businessRegistrationType;

    private String businessLogoUrl;


    // BANK DETAILS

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


    // TAXABLE AMOUNT

    private BigDecimal totalTaxableAmount;


    // GST AMOUNTS

    private BigDecimal cgstAmount;

    private BigDecimal sgstAmount;

    private BigDecimal igstAmount;

    private BigDecimal totalTaxAmount;


    // QUOTATION TOTALS

    private BigDecimal subtotal;

    private BigDecimal totalDiscount;

    private BigDecimal roundOff;

    private BigDecimal grandTotal;


    // QUOTATION STATUS

    private String quotationStatus;


    // CONVERSION DETAILS

    private Boolean convertedToInvoice;

    private Long salesInvoiceId;

    private LocalDateTime convertedAt;


    // NOTES

    private String quotationNotes;

    private String termsAndConditions;


    // QUOTATION ITEMS

    private List<QuotationItemResponse> items;


    // TIMESTAMPS

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
