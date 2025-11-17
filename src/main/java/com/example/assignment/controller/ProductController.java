package com.example.assignment.controller;


import com.example.assignment.dto.product.ProductRequestDto;
import com.example.assignment.dto.product.ProductResponseDto;
import com.example.assignment.entity.Product;
import com.example.assignment.service.product.ProductService;
import com.example.assignment.utils.ApiResponse;
import com.example.assignment.utils.mapper.ProductMapper;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final ProductMapper productMapper;

    public ProductController(ProductService productService, ProductMapper productMapper) {
        this.productService = productService;
        this.productMapper = productMapper;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<?>> createProduct(@RequestBody List<ProductRequestDto> productDtos) {
        List<Product> products = productDtos.stream()
                .map(productMapper::toEntity)
                .collect(Collectors.toList());

        List<Product> saved = productService.saveAll(products);
        List<ProductResponseDto> responseDtos = saved.stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(new ApiResponse<>(true, saved.size() + " products created", responseDtos));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProductResponseDto>>> getProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String sort
    ) {
        Sort.Direction direction = sort.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, "id"));

        Page<Product> products = productService.getProducts(category, minPrice, maxPrice, pageable);

        Page<ProductResponseDto> dtoPage = products.map(productMapper::toDto);
        return ResponseEntity.ok(new ApiResponse<>(true, "Products fetched", dtoPage));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponseDto>> getProductById(@PathVariable Long id) {
        Product product = productService.findById(id);
        if (product == null) {
            return ResponseEntity.status(404)
                    .body(new ApiResponse<>(false, "Product not found", null));
        }
        return ResponseEntity.ok(new ApiResponse<>(true, "Product found", productMapper.toDto(product)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponseDto>> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductRequestDto dto
    ) {
        Product existing = productService.findById(id);
        if (existing == null) {
            return ResponseEntity.status(404)
                    .body(new ApiResponse<>(false, "Product not found", null));
        }

        productMapper.updateEntity(existing, dto);

        Product updated = productService.save(existing);
        return ResponseEntity.ok(new ApiResponse<>(true, "Product updated", productMapper.toDto(updated)));
    }


    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        Product product = productService.findById(id);
        if (product == null) {
            return ResponseEntity.status(404)
                    .body(new ApiResponse<>(false, "Product not found", null));
        }

        productService.deleteById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Product deleted", null));
    }
}
