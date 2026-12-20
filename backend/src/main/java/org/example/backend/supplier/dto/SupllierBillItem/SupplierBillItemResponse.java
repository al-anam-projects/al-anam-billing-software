
package org.example.backend.supplier.dto.SupllierBillItem;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SupplierBillItemResponse {

    private Long id;

    private Long supplierBillId;

    private String supplierProductName;

    private BigDecimal quantity;

    private BigDecimal unitPrice;

    private BigDecimal gstPercentage;

    private BigDecimal gstAmount;

    private BigDecimal totalAmount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
