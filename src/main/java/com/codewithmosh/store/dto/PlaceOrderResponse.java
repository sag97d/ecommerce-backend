package com.codewithmosh.store.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@AllArgsConstructor
public class PlaceOrderResponse {
    private Long orderId;
    private String status;
    private LocalDateTime createdAt;
    private List<OrderItemResponse> items;
    private BigDecimal total;
}