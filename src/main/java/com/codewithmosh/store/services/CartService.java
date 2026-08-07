package com.codewithmosh.store.services;

import com.codewithmosh.store.dto.*;
import com.codewithmosh.store.entities.*;
import com.codewithmosh.store.repositories.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@AllArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    // Get or create cart for a user
    // If user doesn't have a cart yet, we create one automatically
    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    var user = userRepository.findById(userId)
                            .orElseThrow(() -> new RuntimeException("User not found"));
                    var cart = new Cart();
                    cart.setUser(user);
                    return cartRepository.save(cart);
                });
    }

    // Add item to cart
    public CartResponse addItem(Long userId, CartItemRequest request) {
        var cart = getOrCreateCart(userId);

        var product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Check if this product is already in cart → just increase quantity
        var existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst();

        if (existingItem.isPresent()) {
            existingItem.get().setQuantity(
                    existingItem.get().getQuantity() + request.getQuantity()
            );
            cartItemRepository.save(existingItem.get());
        } else {
            // New item
            var cartItem = new CartItem();
            cartItem.setProduct(product);
            cartItem.setQuantity(request.getQuantity());
            cart.addItem(cartItem);
        }

        cartRepository.save(cart);
        return toCartResponse(cart);
    }

    // Get cart contents
    public CartResponse getCart(Long userId) {
        var cart = getOrCreateCart(userId);
        return toCartResponse(cart);
    }

    // Update quantity of an item
    public CartResponse updateItem(Long userId, Long itemId, CartItemRequest request) {
        var cart = getOrCreateCart(userId);

        var item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item not found in cart"));

        item.setQuantity(request.getQuantity());
        cartItemRepository.save(item);
        return toCartResponse(cart);
    }

    // Remove one item from cart
    public CartResponse removeItem(Long userId, Long itemId) {
        var cart = getOrCreateCart(userId);

        var item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item not found in cart"));

        cart.removeItem(item);
        cartRepository.save(cart);
        return toCartResponse(cart);
    }

    // Clear entire cart
    public void clearCart(Long userId) {
        var cart = getOrCreateCart(userId);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    // Convert Cart entity → CartResponse DTO
    private CartResponse toCartResponse(Cart cart) {
        List<CartItemResponse> itemResponses = cart.getItems().stream()
                .map(item -> {
                    BigDecimal unitPrice = item.getProduct().getPrice();
                    BigDecimal subtotal = unitPrice.multiply(
                            BigDecimal.valueOf(item.getQuantity())
                    );
                    return new CartItemResponse(
                            item.getId(),
                            item.getProduct().getId(),
                            item.getProduct().getName(),
                            item.getQuantity(),
                            unitPrice,
                            subtotal
                    );
                }).toList();

        BigDecimal total = itemResponses.stream()
                .map(CartItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(cart.getId(), itemResponses, total);
    }
}