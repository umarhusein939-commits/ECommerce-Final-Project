package com.example.ecommerce.service;

import com.example.ecommerce.dto.CartItemRequest;
import com.example.ecommerce.dto.CartItemUpdateRequest;
import com.example.ecommerce.dto.CartResponse;

public interface CartService {
    CartResponse getMyCart();
    CartResponse addItemToCart(CartItemRequest request);
    CartResponse updateCartItem(Long itemId, CartItemUpdateRequest request);
    CartResponse removeCartItem(Long itemId);
    void clearCart();
}
