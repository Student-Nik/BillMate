package com.billmate.dto;

import java.math.BigDecimal;

import com.billmate.enums.ProductStatus;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductUpdateRequestDTO {

	@NotNull(message = "Selling price is required")
    private BigDecimal sellingPrice;

    @NotNull(message = "Minimum stock is required")
    private Integer minStock;

    @NotNull(message = "Status is required")
    private ProductStatus status;
}
