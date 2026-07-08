package com.billmate.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.billmate.entity.Products;

@Repository
public interface ProductsRepository extends JpaRepository<Products, Integer>{

	boolean existsBySku(String sku);
	
	long countByCategories_Id(Integer categoryId);

}
