package com.billmate.service;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.billmate.dto.BulkQrRequestDTO;
import com.billmate.dto.ProductQrResponseDTO;
import com.billmate.dto.ProductUpdateRequestDTO;
import com.billmate.dto.ProductUpdateResponseDTO;
import com.billmate.dto.ProductsByCategoryResponseDTO;
import com.billmate.dto.ProductsListResponseDTO;
import com.billmate.dto.ProductsRequestDTO;
import com.billmate.dto.ProductsResponseDTO;
import com.billmate.entity.Categories;
import com.billmate.entity.Products;
import com.billmate.enums.ProductStatus;
import com.billmate.repository.CategoriesRepository;
import com.billmate.repository.ProductsRepository;
import com.billmate.utility.QRCodeGeneratorUtility;
import com.billmate.utility.QRGeneratorUtility;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

@Service
public class ProductsService {

	private final ProductsRepository productsRepository;
	private final CategoriesRepository categoriesRepository;
	private final QRGeneratorUtility qrGeneratorUtility;
	private final QRCodeGeneratorUtility qrCodeGeneratorUtility;
	
	private ProductsService(ProductsRepository productsRepository, CategoriesRepository categoriesRepository,
			QRGeneratorUtility qrGeneratorUtility, QRCodeGeneratorUtility qrCodeGeneratorUtility) {
		super();
		this.productsRepository = productsRepository;
		this.categoriesRepository = categoriesRepository;
		this.qrGeneratorUtility = qrGeneratorUtility;
		this.qrCodeGeneratorUtility = qrCodeGeneratorUtility;
	}

	// Create Product
	public ProductsResponseDTO createProduct(ProductsRequestDTO productsRequestDto)	{
		
		if(productsRepository.existsBySku(productsRequestDto.getSku())) {
			throw new RuntimeException("SKU already exists");
		}
		
		Categories categories = categoriesRepository.findById(productsRequestDto.getCategoryId())
				.orElseThrow(() -> new RuntimeException("Category not found"));

		Products products = new Products();
		products.setName(productsRequestDto.getName());
		products.setBrand(productsRequestDto.getBrand());
	    products.setSku(productsRequestDto.getSku());
	    products.setCategories(categories);
	    products.setPurchasePrice(productsRequestDto.getPurchasePrice());
	    products.setSellingPrice(productsRequestDto.getSellingPrice());
	    products.setGstRate(productsRequestDto.getGstRate());
	    products.setStock(productsRequestDto.getStock());
	    products.setMinStock(productsRequestDto.getMinStock());
	    products.setUnit(productsRequestDto.getUnit());
	    
	    String qrValue = qrGeneratorUtility.generateQrValue();
	    products.setQrCodeValue(qrValue);
	    products.setQrGenerated(true);
	    
	    products.setStatus(ProductStatus.ACTIVE);
		
	    Products savedProduct = productsRepository.save(products);

	    ProductsResponseDTO response = new ProductsResponseDTO();
	    response.setId(savedProduct.getId());
	    response.setName(savedProduct.getName());
	    response.setSku(savedProduct.getSku());
	    response.setQrCodeValue(savedProduct.getQrCodeValue());
	    response.setQrGenerated(savedProduct.getQrGenerated());

	    return response;
	}
	
	// Soft delete product (sets status=INACTIVE)
	public Map<String, String> deleteProduct(Integer id){
		
		Products product = productsRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("Product not found"));
		
		if (product.getStatus() == ProductStatus.INACTIVE) {
		    throw new RuntimeException("Product is already inactive");
		}
		
		product.setStatus(ProductStatus.INACTIVE);

	    productsRepository.save(product);

	    Map<String, String> response = new HashMap<>();
	    response.put("message", "Product deactivated. Historical billing data preserved.");

	    return response;
	}
	
	// Update Product
	public ProductUpdateResponseDTO updateProduct(
	        Integer id,
	        ProductUpdateRequestDTO productUpdateRequestDTO) {

	    Products product = productsRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("Product not found"));

	    product.setSellingPrice(productUpdateRequestDTO.getSellingPrice());
	    product.setMinStock(productUpdateRequestDTO.getMinStock());
	    product.setStatus(productUpdateRequestDTO.getStatus());

	    productsRepository.save(product);

	    return new ProductUpdateResponseDTO(
	            product.getId(),
	            "Product updated successfully");
	}
	
	// Products by Category
	public List<ProductsByCategoryResponseDTO> getAllCategories() {

	    List<Categories> categories = categoriesRepository.findAll();

	    List<ProductsByCategoryResponseDTO> response = new ArrayList<>();

	    for (Categories category : categories) {
	        long count = productsRepository.countByCategories_Id(category.getId());
	        response.add(new ProductsByCategoryResponseDTO(
	                category.getId(),
	                category.getName(),
	                count
	        ));
	    }

	    return response;

	}
	
	// Full-text product search with category and pagination filter
	public Page<ProductsListResponseDTO> getProducts(
	        String search,
	        Integer categoryId,
	        ProductStatus status,
	        int page,
	        int size) {

	    Pageable pageable = PageRequest.of(page, size);

	    Page<Products> products =
	            productsRepository.searchProducts(
	                    search,
	                    categoryId,
	                    status,
	                    pageable);

	    return products.map(product ->
	            new ProductsListResponseDTO(
	                    product.getId(),
	                    product.getName(),
	                    product.getBrand(),
	                    product.getSku(),
	                    product.getSellingPrice(),
	                    product.getStock(),
	                    product.getUnit(),
	                    product.getQrGenerated()
	            ));
	}
	
	// Lookup product by QR scan value — used at billing counter
	public ProductQrResponseDTO getProductByQr(String qrValue) {

	    Products product = productsRepository.findByQrCodeValue(qrValue)
	            .orElseThrow(() -> new RuntimeException("Product not found"));

	    return new ProductQrResponseDTO(
	            product.getId(),
	            product.getName(),
	            product.getSellingPrice(),
	            product.getGstRate(),
	            product.getStock(),
	            product.getUnit()
	    );
	}
	
	// Get Product: Helper Method
	public Products getProduct(Integer id) {
	    return productsRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("Product not found"));
	}
	
	// Download QR code as PNG image
	public byte[] downloadQr(Integer productId) {

	    Products product = productsRepository.findById(productId)
	            .orElseThrow(() -> new RuntimeException("Product not found"));

	    return qrCodeGeneratorUtility.generateQRCode(
	            product.getQrCodeValue());

	}
	
	// Generate bulk QR print PDF for selected products
	public ResponseEntity<byte[]> bulkDownloadQR(BulkQrRequestDTO request) {

	    List<Products> products =
	            productsRepository.findAllById(request.getProductIds());

	    if(products.isEmpty()) {
	        throw new RuntimeException("No products found.");
	    }

	    try {

	        ByteArrayOutputStream outputStream =
	                new ByteArrayOutputStream();

	        PdfWriter writer =
	                new PdfWriter(outputStream);

	        PdfDocument pdfDocument =
	                new PdfDocument(writer);

	        Document document =
	                new Document(pdfDocument);

	        document.add(new Paragraph("Product QR Codes")
	        		.setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD))
	                .setFontSize(18)
	                .setTextAlignment(TextAlignment.CENTER));

	        Table table =
	                new Table(UnitValue.createPercentArray(2));

	        table.setWidth(UnitValue.createPercentValue(100));

	        for(Products product : products) {

	            byte[] qr =
	                    qrCodeGeneratorUtility.generateQRCode(
	                            product.getQrCodeValue());

	            ImageData imageData =
	                    ImageDataFactory.create(qr);

	            Image image =
	                    new Image(imageData);

	            image.setWidth(120);
	            image.setHeight(120);

	            Cell cell = new Cell();

	            cell.add(image);

	            cell.add(new Paragraph(product.getName()).setFontSize(18));

	            cell.add(new Paragraph("SKU : "
	                    + product.getSku()));

	            cell.add(new Paragraph("QR : "
	                    + product.getQrCodeValue())
	                    .setFontSize(8));

	            table.addCell(cell);

	        }

	        document.add(table);

	        document.close();

	        HttpHeaders headers =
	                new HttpHeaders();

	        headers.setContentType(MediaType.APPLICATION_PDF);

	        headers.setContentDisposition(
	                ContentDisposition
	                        .attachment()
	                        .filename("Product-QRs.pdf")
	                        .build());

	        return new ResponseEntity<>(
	                outputStream.toByteArray(),
	                headers,
	                HttpStatus.OK);

	    }
	    catch(Exception e) {

	        throw new RuntimeException(
	                "Unable to generate PDF.", e);

	    }

	}
	
}
