
package org.example.backend.salesinvoice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
@NoArgsConstructor
@AllArgsConstructor
public class CustomerPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_invoice_id", nullable = false)
    private SalesInvoice salesInvoice;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Column(name = "payment_method", nullable = false, length = 30)
    private String paymentMethod;

    @Column(name = "transaction_reference", length = 150)
    private String transactionReference;

    @Column(length = 500)
    private String notes;

    // COMPLETED or other supported payment state.
    @Column(name = "payment_status", nullable = false, length = 20)
    private String paymentStatus = "COMPLETED";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;

        if (paymentStatus == null || paymentStatus.isBlank()) {
            paymentStatus = "COMPLETED";
        }

        if (paymentDate == null) {
            paymentDate = LocalDate.now();
        }

        if (amount == null) {
            amount = BigDecimal.ZERO;
        }

        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();

        if (amount != null) {
            amount = amount.setScale(2, RoundingMode.HALF_UP);
        }
    }
}
