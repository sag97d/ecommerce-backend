package com.codewithmosh.store.services;

import com.codewithmosh.store.dto.OrderItemResponse;
import com.codewithmosh.store.dto.PlaceOrderResponse;
import com.codewithmosh.store.entities.Order;
import com.codewithmosh.store.entities.OrderItem;
import com.codewithmosh.store.entities.OrderStatus;
import com.codewithmosh.store.repositories.CartRepository;
import com.codewithmosh.store.repositories.OrderRepository;
import com.codewithmosh.store.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@AllArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final CartService cartService;

    // @Transactional means:
    // if anything fails midway, the whole operation is rolled back
    // either ALL steps succeed or NONE of them do
    @Transactional
    public PlaceOrderResponse placeOrder(Long userId) {

        // 1. Get user's cart
        var cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        // 2. Validate cart is not empty
        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cannot place order with empty cart");
        }

        // 3. Create new order
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        var order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);

        // 4. Convert each cart item → order item (snapshot the price!)
        cart.getItems().forEach(cartItem -> {
            var orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(cartItem.getProduct().getPrice()); // snapshot price
            order.getItems().add(orderItem);
        });

        // 5. Save the order
        orderRepository.save(order);

        // 6. Clear the cart after order is placed
        cartService.clearCart(userId);

        // 7. Return response
        return toOrderResponse(order);
    }

    // Get all orders for a user
    public List<PlaceOrderResponse> getUserOrders(Long userId) {
        return orderRepository.findByUserId(userId)
                .stream()
                .map(this::toOrderResponse)
                .toList();
    }

    // Get single order
    public PlaceOrderResponse getOrder(Long userId, Long orderId) {
        var order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Make sure this order belongs to this user
        if (!order.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }

        return toOrderResponse(order);
    }

    // Convert Order entity → PlaceOrderResponse DTO
    private PlaceOrderResponse toOrderResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(item -> {
                    BigDecimal subtotal = item.getUnitPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity()));
                    return new OrderItemResponse(
                            item.getProduct().getId(),
                            item.getProduct().getName(),
                            item.getQuantity(),
                            item.getUnitPrice(),
                            subtotal
                    );
                }).toList();

        BigDecimal total = itemResponses.stream()
                .map(OrderItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new PlaceOrderResponse(
                order.getId(),
                order.getStatus().name(),
                order.getCreatedAt(),
                itemResponses,
                total
        );
    }
}