package com.example.assignment.product;

import com.example.assignment.entity.Product;
import com.example.assignment.repository.ProductRepository;
import com.example.assignment.service.product.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        sampleProduct = Product.builder()
                .id(1L)
                .name("Sample Product")
                .description("Test description")
                .price(100.0)
                .stock(5)
                .category("Electronics")
                .build();
    }

    @Test
    void testSaveProduct() {
        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

        Product saved = productService.save(sampleProduct);

        assertThat(saved).isNotNull();
        assertThat(saved.getName()).isEqualTo("Sample Product");
        verify(productRepository, times(1)).save(sampleProduct);
    }

    @Test
    void testFindAllProducts() {
        when(productRepository.findAll()).thenReturn(List.of(sampleProduct));

        List<Product> products = productService.findAll();

        assertThat(products).hasSize(1);
        assertThat(products.get(0).getCategory()).isEqualTo("Electronics");
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void testFindById() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

        Product result = productService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);

        verify(productRepository, times(1)).findById(1L);
    }


    @Test
    void testDeleteById() {
        Long productId = 1L;

        productService.deleteById(productId);

        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        verify(productRepository, times(1)).deleteById(captor.capture());
        assertThat(captor.getValue()).isEqualTo(productId);
    }

    @Test
    void testGetProducts_WithCategoryAndPriceRange() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(sampleProduct));

        when(productRepository.findByCategoryAndPriceBetween("Electronics", 50.0, 150.0, pageable))
                .thenReturn(page);

        Page<Product> result = productService.getProducts("Electronics", 50.0, 150.0, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Sample Product");
        verify(productRepository, times(1))
                .findByCategoryAndPriceBetween("Electronics", 50.0, 150.0, pageable);
    }
}
