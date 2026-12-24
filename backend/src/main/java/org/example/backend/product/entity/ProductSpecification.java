
package org.example.backend.product.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(
        name = "product_specifications",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_product_specification_key",
                        columnNames = {"product_id", "spec_key"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_product_specification_product",
                        columnList = "product_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductSpecification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Parent product
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // Specification name
    @Column(name = "spec_key", nullable = false, length = 150)
    private String specKey;

    // Specification value
    @Column(name = "spec_value", nullable = false, length = 500)
    private String specValue;
}
