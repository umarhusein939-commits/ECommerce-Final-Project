package com.example.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private Long id;
    private String brand;
    private String model;
    private String description;
    private BigDecimal price;
    private Integer amount;
    private String imageUrl;
    private Double rating;
    private Long categoryId;
    private String categoryName;
    private Long sellerId;
    private String sellerUsername;
}
