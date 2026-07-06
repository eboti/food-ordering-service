package com.nocompany.foodordering.dto;

import java.math.BigDecimal;

public class OrderItemResponse {
    public Long id;
    public Long menuItemId;
    public String itemName;
    public BigDecimal unitPrice;
    public Integer quantity;
    public String specialInstructions;

    public OrderItemResponse() {}
}
