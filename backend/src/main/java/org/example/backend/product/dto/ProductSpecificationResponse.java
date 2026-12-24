
package org.example.backend.product.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductSpecificationResponse {

    private Long id;

    private Long productId;

    private String specKey;

    private String specValue;
}
