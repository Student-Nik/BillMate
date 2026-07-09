package com.billmate.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductQrResponseDTO {

	private Integer id;

    private String name;

    private BigDecimal sellingPrice;

    private Double gstRate;

    private Integer stock;

    private String unit;

}
