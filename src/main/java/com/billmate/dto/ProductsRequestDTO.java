package com.billmate.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductsRequestDTO {

	@NotBlank(message = "Product name is required")
    private String name;

    private String brand;

    @NotBlank(message = "SKU is required")
    private String sku;

    @NotNull(message = "Category ID is required")
    private Integer categoryId;

    @NotNull(message = "Purchase price is required")
    private BigDecimal purchasePrice;

    @NotNull(message = "Selling price is required")
    private BigDecimal sellingPrice;

    @NotNull(message = "GST rate is required")
    private Double gstRate;

    @NotNull(message = "Stock is required")
    private Integer stock;

    @NotNull(message = "Minimum stock is required")
    private Integer minStock;

    @NotBlank(message = "Unit is required")
    private String unit;
}
