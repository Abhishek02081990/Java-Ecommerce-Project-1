package com.example.assignment.repository;

import com.example.assignment.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findByCategory(String category, Pageable pageable);

    Page<Product> findByPriceBetween(Double minPrice, Double maxPrice, Pageable pageable);

    Page<Product> findByCategoryAndPriceBetween(String category, Double minPrice, Double maxPrice, Pageable pageable);

    Page<Product> findByCategoryAndPriceGreaterThanEqual(String category, Double minPrice, Pageable pageable);

    Page<Product> findByCategoryAndPriceLessThanEqual(String category, Double maxPrice, Pageable pageable);

    Page<Product> findByPriceGreaterThanEqual(Double minPrice, Pageable pageable);

    Page<Product> findByPriceLessThanEqual(Double maxPrice, Pageable pageable);

}
