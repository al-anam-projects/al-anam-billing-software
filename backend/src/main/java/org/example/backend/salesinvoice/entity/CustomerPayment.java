
package org.example.backend.salesinvoice.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "customer_payments",
        schema = "sales_invoice",
        indexes = {
                @Index(name = "idx_customer_payment_invoice", columnList = "sales_invoice_id"),
                @Index(name = "idx_customer_payment_date", columnList = "payment_date"),
                @Index(name = "idx_customer_payment_reference", columnList = "transaction_reference")
        }
)
@Getter
@Setter
public class CustomerPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    // INVOICE RELATIONSHIP

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_invoice_id", nullable = false)
    private SalesInvoice salesInvoice;


    // PAYMENT DETAILS

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate paymentDate;

    @Column(nullable = false, length = 30)
    private String paymentMethod;

    // CASH / UPI / BANK_TRANSFER

    @Column(length = 150)
    private String transactionReference;

    @Column(length = 500)
    private String notes;


    // PAYMENT RECORD STATUS

    @Column(nullable = false, length = 20)
    private String paymentStatus = "COMPLETED";

    // COMPLETED / REVERSED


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

        if (paymentStatus == null) {
            paymentStatus = "COMPLETED";
        }

        if (paymentDate == null) {
            paymentDate = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
