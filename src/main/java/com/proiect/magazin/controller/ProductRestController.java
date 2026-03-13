package com.proiect.magazin.controller;

import com.proiect.magazin.dto.ProductDTO;
import com.proiect.magazin.model.Product;
import com.proiect.magazin.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API controller for product operations.
 * Exposes endpoints consumed by the Angular frontend.
 */
@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:4200")
public class ProductRestController {

    private final ProductService productService;

    public ProductRestController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * GET /api/products — returns all products as DTOs.
     */
    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProductDTOs());
    }

    /**
     * GET /api/products/{id} — returns a single product by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        ProductDTO dto = new ProductDTO(
                product.getId(),
                product.getNume(),
                product.getPret(),
                product.getStoc(),
                product.getCategory().getNume()
        );
        return ResponseEntity.ok(dto);
    }

    /**
     * GET /api/products/category/{categoryId} — returns products by category.
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ProductDTO>> getProductsByCategory(@PathVariable Long categoryId) {
        List<ProductDTO> products = productService.getAllProductDTOs().stream()
                .filter(p -> {
                    Product prod = productService.getProductById(p.getId());
                    return prod.getCategory().getId().equals(categoryId);
                })
                .toList();
        return ResponseEntity.ok(products);
    }
}
