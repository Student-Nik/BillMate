package com.billmate.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductsListResponseDTO {

	private Integer id;

    private String name;

    private String brand;

    private String sku;

    private BigDecimal sellingPrice;

    private Integer stock;

    private String unit;

    private Boolean hasQr;
}
