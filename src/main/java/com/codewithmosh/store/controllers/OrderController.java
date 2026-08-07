package com.codewithmosh.store.controllers;

import com.codewithmosh.store.dto.PlaceOrderResponse;
import com.codewithmosh.store.security.AuthHelper;
import com.codewithmosh.store.services.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Orders", description = "Place and view orders")

@RestController
@RequestMapping("/orders")
@AllArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final AuthHelper authHelper;


    // Place order from cart
    @Operation(summary = "Place order from cart")
    @PostMapping
    public PlaceOrderResponse placeOrder() {
        return orderService.placeOrder(authHelper.getCurrentUserId());
    }

    // Get all my orders
    @Operation(summary = "Get all my orders")
    @GetMapping
    public List<PlaceOrderResponse> getMyOrders() {
        return orderService.getUserOrders(authHelper.getCurrentUserId());
    }

    // Get specific order
    @Operation(summary = "Get a specific order by ID")
    @GetMapping("/{orderId}")
    public PlaceOrderResponse getOrder(@PathVariable Long orderId) {
        return orderService.getOrder(authHelper.getCurrentUserId(), orderId);
    }
}