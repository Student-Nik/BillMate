package com.billmate.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.billmate.entity.Products;
import com.billmate.enums.ProductStatus;

@Repository
public interface ProductsRepository extends JpaRepository<Products, Integer>{

	boolean existsBySku(String sku);
	
	long countByCategories_Id(Integer categoryId);
	
	@Query("""
			SELECT p
			FROM Products p
			WHERE
			(:search IS NULL OR
			LOWER(p.name) LIKE LOWER(CONCAT('%',:search,'%'))
			OR LOWER(p.brand) LIKE LOWER(CONCAT('%',:search,'%'))
			OR LOWER(p.sku) LIKE LOWER(CONCAT('%',:search,'%')))
			AND (:categoryId IS NULL OR p.categories.id=:categoryId)
			AND (:status IS NULL OR p.status=:status)
			""")
			Page<Products> searchProducts(
			        @Param("search") String search,
			        @Param("categoryId") Integer categoryId,
			        @Param("status") ProductStatus status,
			        Pageable pageable);

	Optional<Products> findByQrCodeValue(String qrCodeValue);
}
