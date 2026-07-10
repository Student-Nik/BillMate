package com.billmate.controller;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.billmate.dto.BulkQrRequestDTO;
import com.billmate.dto.ProductQrResponseDTO;
import com.billmate.dto.ProductUpdateRequestDTO;
import com.billmate.dto.ProductUpdateResponseDTO;
import com.billmate.dto.ProductsByCategoryResponseDTO;
import com.billmate.dto.ProductsListResponseDTO;
import com.billmate.dto.ProductsRequestDTO;
import com.billmate.dto.ProductsResponseDTO;
import com.billmate.entity.Products;
import com.billmate.enums.ProductStatus;
import com.billmate.service.ProductsService;

import jakarta.validation.Valid;

@RestController
public class ProductsController {

	private final ProductsService productsService;

	private ProductsController(ProductsService productsService) {
		super();
		this.productsService = productsService;
	}
	
	// POST Product
	@PostMapping("/api/v1/products")
    public ResponseEntity<ProductsResponseDTO> createProduct(
            @Valid @RequestBody ProductsRequestDTO productSRequestDTO){
        return ResponseEntity.status(HttpStatus.OK)
        		.body(productsService.createProduct(productSRequestDTO));
    }
	
	// Delete Product (Soft Delete)
	@DeleteMapping("/api/v1/products/{id}")
	public ResponseEntity<Map<String, String>> deleteProduct(
	        @PathVariable Integer id) {
	    return ResponseEntity.ok(productsService.deleteProduct(id));
	}
	
	// Update Product
	@PutMapping("/api/v1/products/{id}")
	public ResponseEntity<ProductUpdateResponseDTO> updateProduct(
	        @PathVariable Integer id,
	        @Valid @RequestBody ProductUpdateRequestDTO request) {
	    return ResponseEntity.ok(
	            productsService.updateProduct(id, request));
	}
	
	//  Products by Category
	@GetMapping("/api/v1/products/categories")
	public ResponseEntity<List<ProductsByCategoryResponseDTO>> getCategories() {
	    return ResponseEntity.ok(productsService.getAllCategories());
	}
	
	// Full-text product search with category and pagination filter
	@GetMapping("/api/v1/products")
	public ResponseEntity<Page<ProductsListResponseDTO>> getProducts(
	        @RequestParam(required = false) String search,
	        @RequestParam(required = false) Integer category,
	        @RequestParam(required = false) ProductStatus status,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "20") int size) {
	    return ResponseEntity.ok(
	            productsService.getProducts(
	                    search,
	                    category,
	                    status,
	                    page,
	                    size));

	}
	
	@GetMapping("/api/v1/products/qr/{qrValue}")
	public ResponseEntity<ProductQrResponseDTO> getProductByQr(
	        @PathVariable String qrValue) {
	    return ResponseEntity.ok(
	            productsService.getProductByQr(qrValue));
	}
	
	// Download QR code as PNG image
	@GetMapping("/api/v1/products/{id}/qr/download")
	public ResponseEntity<byte[]> downloadQr(
	        @PathVariable Integer id) {

	    byte[] image = productsService.downloadQr(id);

	    Products product = productsService.getProduct(id);

	    return ResponseEntity.ok()
	            .header(
	                    HttpHeaders.CONTENT_DISPOSITION,
	                    "attachment; filename=\"QR-" +
	                            product.getSku() +
	                            ".png\"")
	            .contentType(MediaType.IMAGE_PNG)
	            .body(image);
	}
	
	@PostMapping("/api/v1/products/qr/bulk-download")
	public ResponseEntity<byte[]> bulkDownloadQR(
	        @RequestBody BulkQrRequestDTO request){
	    return productsService.bulkDownloadQR(request);

	}
	
}
