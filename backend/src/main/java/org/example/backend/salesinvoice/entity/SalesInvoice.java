
package org.example.backend.salesinvoice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import org.example.backend.bussinessSetings.entity.BusinessSettings;
import org.example.backend.customer.entity.Customer;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "sales_invoices",
        schema = "sales_invoice",
        indexes = {
                @Index(name = "idx_sales_invoice_number", columnList = "invoice_number"),
                @Index(name = "idx_sales_invoice_date", columnList = "invoice_date"),
                @Index(name = "idx_sales_invoice_customer", columnList = "customer_id"),
                @Index(name = "idx_sales_invoice_status", columnList = "invoice_status"),
                @Index(name = "idx_sales_invoice_payment_status", columnList = "payment_status")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SalesInvoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Invoice details
    @Column(name = "invoice_number", nullable = false, unique = true, length = 30)
    private String invoiceNumber;

    @Column(name = "invoice_date", nullable = false)
    private LocalDate invoiceDate;

    @Column(name = "purchase_order_number", length = 100)
    private String purchaseOrderNumber;

    // Customer relationship
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    // Customer snapshot
    @Column(name = "customer_name", nullable = false, length = 150)
    private String customerName;

    @Column(name = "customer_phone", length = 15)
    private String customerPhone;

    @Column(name = "customer_address", length = 255)
    private String customerAddress;

    @Column(name = "customer_city", length = 100)
    private String customerCity;

    @Column(name = "customer_district", length = 100)
    private String customerDistrict;

    @Column(name = "customer_state", length = 100)
    private String customerState;

    @Column(name = "customer_pincode", length = 10)
    private String customerPincode;

    @Column(name = "customer_gst_number", length = 20)
    private String customerGstNumber;

    @Column(name = "customer_state_code", length = 2)
    private String customerStateCode;

    // Business relationship
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_settings_id", nullable = false)
    private BusinessSettings businessSettings;

    // Business snapshot
    @Column(name = "business_name", nullable = false, length = 150)
    private String businessName;

    @Column(name = "business_address", length = 255)
    private String businessAddress;

    @Column(name = "business_city", length = 100)
    private String businessCity;

    @Column(name = "business_district", length = 100)
    private String businessDistrict;

    @Column(name = "business_state", length = 100)
    private String businessState;

    @Column(name = "business_state_code", length = 2)
    private String businessStateCode;

    @Column(name = "business_pincode", length = 10)
    private String businessPincode;

    @Column(name = "business_phone", length = 20)
    private String businessPhone;

    @Column(name = "business_email", length = 150)
    private String businessEmail;

    @Column(name = "business_gst_number", length = 20)
    private String businessGstNumber;

    @Column(name = "business_registration_type", length = 30)
    private String businessRegistrationType;

    @Column(name = "business_logo_url", length = 500)
    private String businessLogoUrl;

    // Bank snapshot
    @Column(name = "bank_name", length = 150)
    private String bankName;

    @Column(name = "account_holder_name", length = 150)
    private String accountHolderName;

    @Column(name = "account_number", length = 50)
    private String accountNumber;

    @Column(name = "ifsc_code", length = 20)
    private String ifscCode;

    @Column(name = "branch_name", length = 150)
    private String branchName;

    @Column(name = "upi_id", length = 100)
    private String upiId;

    @Column(name = "authorized_person_name", length = 150)
    private String authorizedPersonName;

    // Pricing
    @Column(name = "price_type", nullable = false, length = 20)
    private String priceType = "WHOLESALE";

    // GST
    @Column(name = "gst_enabled", nullable = false)
    private Boolean gstEnabled = false;

    @Column(name = "gst_rate", precision = 5, scale = 2, nullable = false)
    private BigDecimal gstRate = BigDecimal.ZERO;

    @Column(name = "place_of_supply", length = 100)
    private String placeOfSupply;

    @Column(name = "place_of_supply_state_code", length = 2)
    private String placeOfSupplyStateCode;

    // Invoice totals
    @Column(name = "total_taxable_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal totalTaxableAmount = BigDecimal.ZERO;

    @Column(name = "cgst_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal cgstAmount = BigDecimal.ZERO;

    @Column(name = "sgst_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal sgstAmount = BigDecimal.ZERO;

    @Column(name = "igst_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal igstAmount = BigDecimal.ZERO;

    @Column(name = "total_tax_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal totalTaxAmount = BigDecimal.ZERO;

    @Column(name = "subtotal", precision = 12, scale = 2, nullable = false)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "total_discount", precision = 12, scale = 2, nullable = false)
    private BigDecimal totalDiscount = BigDecimal.ZERO;

    @Column(name = "round_off", precision = 12, scale = 2, nullable = false)
    private BigDecimal roundOff = BigDecimal.ZERO;

    // Original invoice total. Never overwrite this for returns.
    @Column(name = "grand_total", precision = 12, scale = 2, nullable = false)
    private BigDecimal grandTotal = BigDecimal.ZERO;

    // Return summary
    @Column(name = "total_returned_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal totalReturnedAmount = BigDecimal.ZERO;

    // Original grand total minus completed return amounts.
    @Column(name = "adjusted_grand_total", precision = 12, scale = 2, nullable = false)
    private BigDecimal adjustedGrandTotal = BigDecimal.ZERO;

    // Payment summary
    @Column(name = "total_paid", precision = 12, scale = 2, nullable = false)
    private BigDecimal totalPaid = BigDecimal.ZERO;

    @Column(name = "balance_due", precision = 12, scale = 2, nullable = false)
    private BigDecimal balanceDue = BigDecimal.ZERO;

    @Column(name = "payment_status", nullable = false, length = 20)
    private String paymentStatus = "UNPAID";

    @Column(name = "invoice_status", nullable = false, length = 20)
    private String invoiceStatus = "DRAFT";

    @Column(name = "invoice_notes", length = 1000)
    private String invoiceNotes;

    @Column(name = "terms_and_conditions", length = 2000)
    private String termsAndConditions;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (invoiceDate == null) invoiceDate = LocalDate.now();

        totalTaxableAmount = safeAmount(totalTaxableAmount);
        cgstAmount = safeAmount(cgstAmount);
        sgstAmount = safeAmount(sgstAmount);
        igstAmount = safeAmount(igstAmount);
        totalTaxAmount = safeAmount(totalTaxAmount);
        subtotal = safeAmount(subtotal);
        totalDiscount = safeAmount(totalDiscount);
        roundOff = safeAmount(roundOff);
        grandTotal = safeAmount(grandTotal);
        totalReturnedAmount = safeAmount(totalReturnedAmount);
        totalPaid = safeAmount(totalPaid);
        balanceDue = safeAmount(balanceDue);

        if (gstEnabled == null) gstEnabled = false;
        if (gstRate == null) gstRate = BigDecimal.ZERO;

        if (adjustedGrandTotal == null ||
                adjustedGrandTotal.compareTo(BigDecimal.ZERO) == 0) {
            adjustedGrandTotal = grandTotal;
        } else {
            adjustedGrandTotal = safeAmount(adjustedGrandTotal);
        }

        if (paymentStatus == null) paymentStatus = "UNPAID";
        if (invoiceStatus == null) invoiceStatus = "DRAFT";
        if (priceType == null) priceType = "WHOLESALE";
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    private BigDecimal safeAmount(BigDecimal amount) {
        return amount == null
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : amount.setScale(2, RoundingMode.HALF_UP);
    }
}
