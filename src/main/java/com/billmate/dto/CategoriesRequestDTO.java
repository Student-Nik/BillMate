package com.billmate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoriesRequestDTO {

	@NotBlank(message="Category name is Required!")
	@Size(min = 3, max = 30, message = "Category Name must be between 3 and 30 characters")
	private String name;
	
	@NotBlank(message="Category description is Required!")
	@Size(min = 3, max = 50, message = "Category description must be between 3 and 50 characters")
	private String description;
}
