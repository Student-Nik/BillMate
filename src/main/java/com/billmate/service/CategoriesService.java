package com.billmate.service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.billmate.dto.CategoriesRequestDTO;
import com.billmate.entity.Categories;
import com.billmate.repository.CategoriesRepository;

@Service
public class CategoriesService {

	private final CategoriesRepository categoriesRepository;

	private CategoriesService(CategoriesRepository categoriesRepository) {
		super();
		this.categoriesRepository = categoriesRepository;
	}
	
	// POST Category
	
	public ResponseEntity<Map<String, Object>> addCategory(CategoriesRequestDTO categoriesRequestDTO){
		
		Optional<Categories> isExistingCategory = categoriesRepository.findByName(categoriesRequestDTO.getName());
		
		if(isExistingCategory.isPresent()) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
	                .body(Map.of(
	                        "message", "This category already exists!"
	                ));
		}else {
			Categories category = new Categories();
			category.setName(categoriesRequestDTO.getName());
			category.setDescription(categoriesRequestDTO.getDescription());
			category.setCreatedAt(LocalDateTime.now());
			
			categoriesRepository.save(category);
			
			return ResponseEntity.status(HttpStatus.OK)
	                .body(Map.of(
	                        "message", "Category added successfully!",
	                        "category", categoriesRequestDTO
	                ));
		}
	}
}
