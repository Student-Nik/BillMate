package com.billmate.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.billmate.dto.CategoriesRequestDTO;
import com.billmate.service.CategoriesService;

import jakarta.validation.Valid;

@RestController
public class CategoriesController {

	private final CategoriesService categoriesService;

	private CategoriesController(CategoriesService categoriesService) {
		super();
		this.categoriesService = categoriesService;
	}
	
	// POST Category
	@PostMapping("/api/v1/categories")
	public ResponseEntity<Map<String,Object>> addCategory(@Valid @RequestBody CategoriesRequestDTO categoriesRequestDto){
		return categoriesService.addCategory(categoriesRequestDto);
	}
}
