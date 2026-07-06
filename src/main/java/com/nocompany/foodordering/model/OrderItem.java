package com.nocompany.foodordering.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    public Order order;

    // snapshot of the menu item at the time of order
    public Long menuItemId;
    public String itemName;
    public BigDecimal unitPrice;
    public Integer quantity;
    public String specialInstructions;

    public OrderItem() {}
}
