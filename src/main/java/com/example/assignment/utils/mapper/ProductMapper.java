package com.example.assignment.utils.mapper;



import com.example.assignment.dto.product.ProductRequestDto;
import com.example.assignment.dto.product.ProductResponseDto;
import com.example.assignment.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public  Product toEntity(ProductRequestDto dto) {
        Product product = new Product();
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setCategory(dto.getCategory());
        product.setImageUrl(dto.getImageUrl());
        product.setRating(dto.getRating());
        return product;
    }

    public  ProductResponseDto toDto(Product product) {
        ProductResponseDto dto = new ProductResponseDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setStock(product.getStock());
        dto.setCategory(product.getCategory());
        dto.setImageUrl(product.getImageUrl());
        dto.setRating(product.getRating());
        return dto;
    }

    public  void updateEntity(Product existing, ProductRequestDto dto) {
        if (dto.getName() != null) existing.setName(dto.getName());
        if (dto.getDescription() != null) existing.setDescription(dto.getDescription());
        if (dto.getPrice() != null) existing.setPrice(dto.getPrice());
        if (dto.getStock() != null) existing.setStock(dto.getStock());
        if (dto.getCategory() != null) existing.setCategory(dto.getCategory());
        if (dto.getImageUrl() != null) existing.setImageUrl(dto.getImageUrl());
        if (dto.getRating() != null) existing.setRating(dto.getRating());
    }
}
