
package org.example.backend.supplier.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "supplier_bills",
        schema = "suppliers",
        indexes = {
                @Index(
                        name = "idx_supplier_bill_number",
                        columnList = "supplier_invoice_number"
                ),
                @Index(
                        name = "idx_supplier_bill_date",
                        columnList = "purchase_date"
                ),
                @Index(
                        name = "idx_supplier_bill_supplier",
                        columnList = "supplier_id"
                )
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_supplier_invoice_number",
                        columnNames = {
                                "supplier_id",
                                "supplier_invoice_number"
                        }
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SupplierBill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Supplier associated with this purchase bill
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    // Invoice number provided by supplier
    @Column(
            name = "supplier_invoice_number",
            nullable = false,
            length = 100
    )
    private String supplierInvoiceNumber;

    // Purchase invoice date
    @Column(name = "purchase_date", nullable = false)
    private LocalDate purchaseDate;

    // Total purchase bill amount
    @Column(
            name = "total_amount",

            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal totalAmount;

    // Date on which the supplier was paid
    @Column(name = "payment_date")
    private LocalDate paymentDate;

    // Payment transaction type
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", length = 30)
    private SupplierPaymentMethod transactionType;

    // Optional transaction reference
    @Column(name = "transaction_reference", length = 150)
    private String transactionReference;

    // Cloudinary image/PDF URL
    @Column(
            name = "bill_image_url",
            length = 1000
    )
    private String billImageUrl;

    // Cloudinary public ID for update and delete
    @Column(
            name = "bill_image_public_id",
            length = 255
    )
    private String billImagePublicId;

    // Record creation timestamp
    @CreationTimestamp
    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    // Record update timestamp
    @UpdateTimestamp
    @Column(
            name = "updated_at",
            nullable = false
    )
    private LocalDateTime updatedAt;
}
