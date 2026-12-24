
package org.example.backend.product.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ProductRequest {

    @NotBlank(message = "Product name is required")
    @Size(max = 200, message = "Product name cannot exceed 200 characters")
    private String productName;

    @NotBlank(message = "Variant name is required")
    @Size(max = 150, message = "Variant name cannot exceed 150 characters")
    private String variantName;

    @NotBlank(message = "SKU is required")
    @Size(max = 100, message = "SKU cannot exceed 100 characters")
    private String sku;

    @NotBlank(message = "Brand is required")
    @Size(max = 100, message = "Brand cannot exceed 100 characters")
    private String brand = "Vylux";

    @Size(max = 100, message = "Model number cannot exceed 100 characters")
    private String modelNumber;

    @NotNull(message = "Category ID is required")
    @Positive(message = "Category ID must be positive")
    private Long categoryId;

    @NotNull(message = "Purchase price is required")
    @DecimalMin(value = "0.00", message = "Purchase price cannot be negative")
    @Digits(integer = 10, fraction = 2, message = "Invalid purchase price")
    private BigDecimal purchasePrice;

    @NotNull(message = "Wholesale price is required")
    @DecimalMin(value = "0.00", message = "Wholesale price cannot be negative")
    @Digits(integer = 10, fraction = 2, message = "Invalid wholesale price")
    private BigDecimal wholesalePrice;

    @NotNull(message = "Retail price is required")
    @DecimalMin(value = "0.00", message = "Retail price cannot be negative")
    @Digits(integer = 10, fraction = 2, message = "Invalid retail price")
    private BigDecimal retailPrice;

    @NotNull(message = "MRP is required")
    @DecimalMin(value = "0.00", message = "MRP cannot be negative")
    @Digits(integer = 10, fraction = 2, message = "Invalid MRP")
    private BigDecimal mrp;

    // Dynamic product specifications
    @Valid
    private List<@NotNull(message = "Specification cannot be null")
    @Valid ProductSpecificationRequest> specifications = new ArrayList<>();

    // MAIN PRODUCT IMAGE
    private MultipartFile mainImage;

    // SUB IMAGE 1
    private MultipartFile subImage1;

    // SUB IMAGE 2
    private MultipartFile subImage2;
}
