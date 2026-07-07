package com.billmate.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.billmate.dto.ProductsRequestDTO;
import com.billmate.dto.ProductsResponseDTO;
import com.billmate.service.ProductsService;

import jakarta.validation.Valid;

@RestController
public class ProductsController {

	private final ProductsService productsService;

	private ProductsController(ProductsService productsService) {
		super();
		this.productsService = productsService;
	}
	
	@PostMapping("/api/v1/products")
    public ResponseEntity<ProductsResponseDTO> createProduct(
            @Valid @RequestBody ProductsRequestDTO productSRequestDTO){

        return ResponseEntity.status(HttpStatus.OK)
        		.body(productsService.createProduct(productSRequestDTO));

    }
}
