package com.nocompany.foodordering.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class OrderResponse {
    public Long id;
    public Long customerId;
    public Long restaurantId;
    public String status;
    public BigDecimal totalPrice;
    public Instant createdAt;
    public List<OrderItemResponse> items;

    public OrderResponse() {}
}
