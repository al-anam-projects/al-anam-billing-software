
package org.example.backend.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductSpecificationRequest {

    @NotBlank(message = "Specification key is required")
    @Size(max = 150, message = "Specification key cannot exceed 150 characters")
    private String specKey;

    @NotBlank(message = "Specification value is required")
    @Size(max = 500, message = "Specification value cannot exceed 500 characters")
    private String specValue;
}
