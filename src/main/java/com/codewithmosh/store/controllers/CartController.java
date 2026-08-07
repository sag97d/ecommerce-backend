package com.codewithmosh.store.controllers;

import com.codewithmosh.store.dto.CartItemRequest;
import com.codewithmosh.store.dto.CartResponse;
import com.codewithmosh.store.security.AuthHelper;
import com.codewithmosh.store.services.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Cart", description = "Shopping cart management")

@RestController
@RequestMapping("/cart")
@AllArgsConstructor
public class CartController {

    private final CartService cartService;
    private final AuthHelper authHelper;

    // Hardcod userId=1 for testing
    // Later I'll get this from the JWT token automatically
    // private static final Long CURRENT_USER_ID = 1L;


    @Operation(summary = "Get current user's cart")
    @GetMapping
    public CartResponse getCart() {
        return cartService.getCart(authHelper.getCurrentUserId());
    }

    @Operation(summary = "Add item to cart")
    @PostMapping("/items")
    public CartResponse addItem(@RequestBody @Valid CartItemRequest request) {
        return cartService.addItem(authHelper.getCurrentUserId(), request);
    }

    @Operation(summary = "Update item quantity")
    @PutMapping("/items/{itemId}")
    public CartResponse updateItem(
            @PathVariable Long itemId,
            @RequestBody @Valid CartItemRequest request) {
        return cartService.updateItem(authHelper.getCurrentUserId(), itemId, request);
    }

    @Operation(summary = "Remove item from cart")
    @DeleteMapping("/items/{itemId}")
    public CartResponse removeItem(@PathVariable Long itemId) {
        return cartService.removeItem(authHelper.getCurrentUserId(), itemId);
    }

    @Operation(summary = "Clear entire cart")
    @DeleteMapping
    public ResponseEntity<Void> clearCart() {
        cartService.clearCart(authHelper.getCurrentUserId());
        return ResponseEntity.noContent().build();
    }
}