
package org.example.backend.salesinvoice.dto.salesinvoice;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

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

    private String purchaseOrderNumber;


    // PRICE TYPE

    @NotBlank(message = "Price type is required")
    @Pattern(
            regexp = "WHOLESALE|RETAIL",
            message = "Price type must be WHOLESALE or RETAIL"
    )
    private String priceType;


    // GST DETAILS

    private Boolean gstEnabled = false;

    private String placeOfSupply;

    private String placeOfSupplyStateCode;


    // NOTES

    private String invoiceNotes;

    private String termsAndConditions;


    // INITIAL PAYMENT

    @Valid
    private CustomerPaymentRequest initialPayment;


    // INVOICE ITEMS

    @NotEmpty(message = "Invoice must contain at least one product")
    @Valid
    private List<SalesInvoiceItemRequest> items;

}
