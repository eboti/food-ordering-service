package com.nocompany.foodordering.dto;

import java.util.List;

public class PlaceOrderRequest {
    public Long customerId;
    public Long restaurantId;
    public List<OrderItemRequest> items;

    public PlaceOrderRequest() {}
}
