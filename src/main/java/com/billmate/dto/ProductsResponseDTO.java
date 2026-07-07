package com.billmate.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductsResponseDTO {

	private Integer id;

    private String name;

    private String sku;

    private String qrCodeValue;

    private Boolean qrGenerated;
}
