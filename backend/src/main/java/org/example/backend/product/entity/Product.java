
package org.example.backend.product.entity;

import org.example.backend.category.entity.Category;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "products",
        indexes = {
                @Index(name = "idx_product_name", columnList = "product_name"),
                @Index(name = "idx_product_status", columnList = "status"),
                @Index(name = "idx_product_category", columnList = "category_id"),
                @Index(name = "idx_product_brand", columnList = "brand")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Product name
    @Column(name = "product_name", nullable = false, length = 200)
    private String productName;

    // Product variant
    @Column(name = "variant_name", nullable = false, length = 150)
    private String variantName;

    // Unique internal product code
    @Column(nullable = false, unique = true, length = 100)
    private String sku;

    // Website-friendly URL
    @Column(nullable = false, unique = true, length = 220)
    private String slug;

    // Default brand
    @Column(nullable = false, length = 100)
    private String brand = "Vylux";

    // Optional manufacturer model number
    @Column(length = 100)
    private String modelNumber;

    // Product category
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    // Buying price
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal purchasePrice;

    // Wholesale selling price
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal wholesalePrice;

    // Retail selling price
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal retailPrice;

    // Maximum retail price
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal mrp;

    // Main product image
    @Column(name = "main_image_url", length = 1000)
    private String mainImageUrl;

    @Column(name = "main_image_public_id", length = 255)
    private String mainImagePublicId;

    // Sub image 1
    @Column(name = "sub_image_1_url", length = 1000)
    private String subImage1Url;

    @Column(name = "sub_image_1_public_id", length = 255)
    private String subImage1PublicId;

    // Sub image 2
    @Column(name = "sub_image_2_url", length = 1000)
    private String subImage2Url;

    @Column(name = "sub_image_2_public_id", length = 255)
    private String subImage2PublicId;

    // Active / inactive
    @Column(nullable = false)
    private Boolean status = true;

    // Dynamic product specifications
    @OneToMany(
            mappedBy = "product",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<ProductSpecification> specifications = new ArrayList<>();

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
