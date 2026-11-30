package com.example.ecommerce.service.Impl;

import com.example.ecommerce.dto.ProductRequest;
import com.example.ecommerce.dto.ProductResponse;
import com.example.ecommerce.entity.Category;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.entity.Role;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.exception.AccessDeniedCustomException;
import com.example.ecommerce.exception.BadRequestException;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.repository.CategoryRepository;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.service.FileStorageService;
import com.example.ecommerce.service.ProductService;
import com.example.ecommerce.service.UserService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserService userService;
    private final FileStorageService fileStorageService;

    @Override
    public Page<ProductResponse> getAllProducts(String search, Long categoryId, BigDecimal minPrice,
                                                BigDecimal maxPrice, Double minRating,
                                                String sortBy, String sortDir, int page, int size) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.toLowerCase().trim() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("brand")), pattern),
                        cb.like(cb.lower(root.get("model")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)
                ));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            if (minRating != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("rating"), minRating));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return productRepository.findAll(spec, pageable).map(this::mapToResponse);
    }

    @Override
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return mapToResponse(product);
    }

    @Override
    public List<ProductResponse> getMyProducts() {
        User currentUser = userService.getCurrentUser();
        return productRepository.findBySellerId(currentUser.getId()).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request, MultipartFile image) {
        User seller = userService.getCurrentUser();
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        String imageUrl = fileStorageService.storeFile(image);

        Product product = Product.builder()
                .brand(request.getBrand())
                .model(request.getModel())
                .description(request.getDescription())
                .price(request.getPrice())
                .amount(request.getAmount())
                .rating(request.getRating() != null ? request.getRating() : 0.0)
                .imageUrl(imageUrl)
                .category(category)
                .seller(seller)
                .build();

        return mapToResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request, MultipartFile image) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != Role.ADMIN && !product.getSeller().getId().equals(currentUser.getId())) {
            throw new AccessDeniedCustomException("You can only edit your own products");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        product.setBrand(request.getBrand());
        product.setModel(request.getModel());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setAmount(request.getAmount());
        if (request.getRating() != null) {
            product.setRating(request.getRating());
        }
        product.setCategory(category);

        if (image != null && !image.isEmpty()) {
            fileStorageService.deleteFile(product.getImageUrl());
            product.setImageUrl(fileStorageService.storeFile(image));
        }

        return mapToResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != Role.ADMIN && !product.getSeller().getId().equals(currentUser.getId())) {
            throw new AccessDeniedCustomException("You can only delete your own products");
        }

        fileStorageService.deleteFile(product.getImageUrl());
        productRepository.delete(product);
    }

    private ProductResponse mapToResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .brand(product.getBrand())
                .model(product.getModel())
                .description(product.getDescription())
                .price(product.getPrice())
                .amount(product.getAmount())
                .imageUrl(product.getImageUrl())
                .rating(product.getRating())
                .categoryId(product.getCategory().getId())
                .categoryName(product.getCategory().getName())
                .sellerId(product.getSeller().getId())
                .sellerUsername(product.getSeller().getUsername())
                .build();
    }
    @Override
    @Transactional
    public ProductResponse uploadProductImage(Long id, MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new BadRequestException("Image file is required");
        }
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != Role.ADMIN && !product.getSeller().getId().equals(currentUser.getId())) {
            throw new AccessDeniedCustomException("You can only upload images for your own products");
        }

        fileStorageService.deleteFile(product.getImageUrl());
        product.setImageUrl(fileStorageService.storeFile(image));
        return mapToResponse(productRepository.save(product));
    }

    @Override
    public Resource loadProductImage(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        if (product.getImageUrl() == null || product.getImageUrl().isBlank()) {
            throw new ResourceNotFoundException("Image not found for product id: " + id);
        }
        try {
            String filename = product.getImageUrl().substring("/uploads/".length());
            java.nio.file.Path filePath = java.nio.file.Paths.get("uploads").toAbsolutePath().resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            }
            throw new ResourceNotFoundException("Image file not found on server");
        } catch (Exception e) {
            throw new ResourceNotFoundException("Image not found");
        }
    }

    @Override
    @Transactional
    public void deleteProductImage(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != Role.ADMIN && !product.getSeller().getId().equals(currentUser.getId())) {
            throw new AccessDeniedCustomException("You can only delete images of your own products");
        }

        if (product.getImageUrl() == null) {
            throw new ResourceNotFoundException("Image not found for product id: " + id);
        }
        fileStorageService.deleteFile(product.getImageUrl());
        product.setImageUrl(null);
        productRepository.save(product);
    }
}
