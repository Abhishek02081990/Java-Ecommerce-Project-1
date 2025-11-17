package com.example.assignment.service.product;

import com.example.assignment.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ProductService {

    Product save(Product product);

    List<Product> saveAll(List<Product> products);

    List<Product> findAll();

    Product findById(Long id);

    Product reduceProductStock(Long id, int quantity);

    void deleteById(Long id);

    Page<Product> getProducts(String category, Double minPrice, Double maxPrice, Pageable pageable);
}
