
package org.example.backend.product.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {

    private Long id;

    private String productName;

    private String variantName;

    private String sku;

    private String slug;

    private String brand;

    private String modelNumber;

    private Long categoryId;

    private String categoryName;

    private BigDecimal purchasePrice;

    private BigDecimal wholesalePrice;

    private BigDecimal retailPrice;

    private BigDecimal mrp;

    // Automatically calculated: MRP - retail price
    private BigDecimal discountAmount;

    // Automatically calculated discount percentage
    private BigDecimal discountPercentage;

    // MAIN IMAGE
    private String mainImageUrl;
    private String mainImagePublicId;

    // SUB IMAGE 1
    private String subImage1Url;
    private String subImage1PublicId;

    // SUB IMAGE 2
    private String subImage2Url;
    private String subImage2PublicId;

    private Boolean status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // Dynamic product specifications
    private List<ProductSpecificationResponse> specifications = new ArrayList<>();
}
