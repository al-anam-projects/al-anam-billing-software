
package org.example.backend.salesinvoice.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;

import org.example.backend.bussinessSetings.entity.BusinessSettings;
import org.example.backend.customer.entity.Customer;

import java.math.BigDecimal;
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
                @Index(name = "idx_sales_invoice_status", columnList = "invoice_status")
        }
)
@Getter
@Setter
public class SalesInvoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    // INVOICE IDENTIFICATION

    @Column(name = "invoice_number", nullable = false, unique = true, length = 30)
    private String invoiceNumber;

    @Column(name = "invoice_date", nullable = false)
    private LocalDate invoiceDate;

    @Column(length = 100)
    private String purchaseOrderNumber;


    // CUSTOMER RELATIONSHIP

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;


    // CUSTOMER SNAPSHOT

    @Column(nullable = false, length = 200)
    private String customerName;

    @Column(length = 20)
    private String customerPhoneNumber;

    @Column(length = 500)
    private String customerAddress;

    @Column(length = 100)
    private String customerCity;

    @Column(length = 100)
    private String customerDistrict;

    @Column(length = 100)
    private String customerState;

    @Column(length = 10)
    private String customerPincode;

    @Column(length = 20)
    private String customerGstNumber;

    @Column(length = 10)
    private String customerStateCode;


    // BUSINESS SETTINGS RELATIONSHIP

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_settings_id", nullable = false)
    private BusinessSettings businessSettings;


    // BUSINESS SNAPSHOT

    @Column(nullable = false, length = 200)
    private String businessName;

    @Column(length = 500)
    private String businessAddress;

    @Column(length = 100)
    private String businessCity;

    @Column(length = 100)
    private String businessDistrict;

    @Column(length = 100)
    private String businessState;

    @Column(length = 10)
    private String businessStateCode;

    @Column(length = 10)
    private String businessPincode;

    @Column(length = 20)
    private String businessPhoneNumber;

    @Column(length = 150)
    private String businessEmail;

    @Column(length = 20)
    private String businessGstNumber;

    @Column(length = 30)
    private String gstRegistrationType;

    @Column(length = 1000)
    private String businessLogoUrl;

    @Column(length = 150)
    private String bankName;

    @Column(length = 150)
    private String accountHolderName;

    @Column(length = 50)
    private String accountNumber;

    @Column(length = 20)
    private String ifscCode;

    @Column(length = 100)
    private String branchName;

    @Column(length = 150)
    private String upiId;

    @Column(length = 100)
    private String authorizedPersonName;


    // PRICE TYPE

    @Column(nullable = false, length = 20)
    private String priceType = "WHOLESALE";

    // WHOLESALE / RETAIL


    // GST DETAILS

    @Column(nullable = false)
    private Boolean gstEnabled = false;

    // Invoice-level GST rate

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal gstRate = BigDecimal.ZERO;

    @Column(length = 100)
    private String placeOfSupply;

    @Column(length = 10)
    private String placeOfSupplyStateCode;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalTaxableAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal cgstAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal sgstAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal igstAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalTaxAmount = BigDecimal.ZERO;


    // INVOICE AMOUNTS

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalDiscount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal roundOff = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal grandTotal = BigDecimal.ZERO;


    // PAYMENT SUMMARY

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPaid = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal balanceDue = BigDecimal.ZERO;

    @Column(nullable = false, length = 30)
    private String paymentStatus = "UNPAID";

    // UNPAID / PARTIALLY_PAID / PAID


    // INVOICE STATUS

    @Column(nullable = false, length = 30)
    private String invoiceStatus = "DRAFT";

    // DRAFT / CONFIRMED / CANCELLED


    // INVOICE NOTES

    @Column(length = 500)
    private String invoiceNotes;

    @Column(length = 1000)
    private String termsAndConditions;


    // TIMESTAMPS

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;


    @PrePersist
    protected void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        createdAt = now;
        updatedAt = now;

        if (gstEnabled == null) {
            gstEnabled = false;
        }

        if (gstRate == null) {
            gstRate = BigDecimal.ZERO;
        }

        if (priceType == null) {
            priceType = "WHOLESALE";
        }

        if (paymentStatus == null) {
            paymentStatus = "UNPAID";
        }

        if (invoiceStatus == null) {
            invoiceStatus = "DRAFT";
        }

        if (totalTaxableAmount == null) {
            totalTaxableAmount = BigDecimal.ZERO;
        }

        if (cgstAmount == null) {
            cgstAmount = BigDecimal.ZERO;
        }

        if (sgstAmount == null) {
            sgstAmount = BigDecimal.ZERO;
        }

        if (igstAmount == null) {
            igstAmount = BigDecimal.ZERO;
        }

        if (totalTaxAmount == null) {
            totalTaxAmount = BigDecimal.ZERO;
        }

        if (subtotal == null) {
            subtotal = BigDecimal.ZERO;
        }

        if (totalDiscount == null) {
            totalDiscount = BigDecimal.ZERO;
        }

        if (roundOff == null) {
            roundOff = BigDecimal.ZERO;
        }

        if (grandTotal == null) {
            grandTotal = BigDecimal.ZERO;
        }

        if (totalPaid == null) {
            totalPaid = BigDecimal.ZERO;
        }

        if (balanceDue == null) {
            balanceDue = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
