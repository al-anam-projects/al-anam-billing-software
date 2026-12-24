
package org.example.backend.salesinvoice.dto.salesinvoice;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

import org.example.backend.salesinvoice.dto.customerpayment.CustomerPaymentRequest;
import org.example.backend.salesinvoice.dto.salesinvoiceitem.SalesInvoiceItemRequest;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class SalesInvoiceRequest {

    // CUSTOMER
    @NotNull(message = "Customer ID is required")
    @Positive(message = "Invalid customer ID")
    private Long customerId;

    // INVOICE DETAILS
    private LocalDate invoiceDate;

    @Size(max = 100, message = "Purchase order number cannot exceed 100 characters")
    private String purchaseOrderNumber;

    // PRICE TYPE
    @NotBlank(message = "Price type is required")
    @Pattern(
            regexp = "^(WHOLESALE|RETAIL)$",
            message = "Price type must be WHOLESALE or RETAIL"
    )
    private String priceType;

    // GST DETAILS
    private Boolean gstEnabled = false;

    @Size(max = 100, message = "Place of supply cannot exceed 100 characters")
    private String placeOfSupply;

    @Pattern(
            regexp = "^$|^[0-9]{2}$",
            message = "State code must contain exactly 2 digits"
    )
    private String placeOfSupplyStateCode;

    // NOTES
    @Size(max = 500, message = "Invoice notes cannot exceed 500 characters")
    private String invoiceNotes;

    @Size(max = 1000, message = "Terms and conditions cannot exceed 1000 characters")
    private String termsAndConditions;

    // INITIAL PAYMENT
    @Valid
    private CustomerPaymentRequest initialPayment;

    // INVOICE ITEMS
    @NotEmpty(message = "Invoice must contain at least one product")
    @Valid
    private List<SalesInvoiceItemRequest> items;
}
