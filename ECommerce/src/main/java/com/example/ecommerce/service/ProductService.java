package com.example.ecommerce.service;
import com.example.ecommerce.dto.ProductRequest;
import com.example.ecommerce.dto.ProductResponse;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {

    Page<ProductResponse> getAllProducts(String search, Long categoryId, BigDecimal minPrice,
                                         BigDecimal maxPrice, Double minRating,
                                         String sortBy, String sortDir, int page, int size);
    ProductResponse getProductById(Long id);
    List<ProductResponse> getMyProducts();
    ProductResponse createProduct(ProductRequest request, MultipartFile image);
    ProductResponse updateProduct(Long id, ProductRequest request, MultipartFile image);
    ProductResponse uploadProductImage(Long id, MultipartFile image);
    Resource loadProductImage(Long id);
    void deleteProductImage(Long id);
    void deleteProduct(Long id);
}
