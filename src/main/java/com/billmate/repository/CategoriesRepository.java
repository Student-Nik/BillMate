package com.billmate.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.billmate.entity.Categories;

@Repository
public interface CategoriesRepository extends JpaRepository<Categories, Integer>{

	Optional<Categories> findByName(String name);
	
	
}
