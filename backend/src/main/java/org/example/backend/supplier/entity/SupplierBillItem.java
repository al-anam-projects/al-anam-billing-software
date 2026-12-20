
package org.example.backend.supplier.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "supplier_bill_items",
        schema = "suppliers",
        indexes = {
                @Index(
                        name = "idx_supplier_bill_item_bill",
                        columnList = "supplier_bill_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SupplierBillItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Parent supplier bill
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "supplier_bill_id",
            nullable = false
    )
    private SupplierBill supplierBill;

    // Product name exactly as written by supplier
    @Column(
            name = "supplier_product_name",
            nullable = false,
            length = 255
    )
    private String supplierProductName;

    // Purchased quantity
    @Column(
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal quantity;

    // Purchase price per unit
    @Column(
            name = "unit_price",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal unitPrice;

    // GST percentage
    @Column(
            name = "gst_percentage",
            precision = 5,
            scale = 2
    )
    private BigDecimal gstPercentage;

    // GST amount
    @Column(
            name = "gst_amount",
            precision = 12,
            scale = 2
    )
    private BigDecimal gstAmount;

    // Final item amount including GST
    @Column(
            name = "total_amount",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal totalAmount;

    @CreationTimestamp
    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(
            name = "updated_at",
            nullable = false
    )
    private LocalDateTime updatedAt;
}
