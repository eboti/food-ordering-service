package com.nocompany.foodordering.controller;

import com.nocompany.foodordering.dto.*;
import com.nocompany.foodordering.model.Order;
import com.nocompany.foodordering.model.OrderItem;
import com.nocompany.foodordering.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@RestController
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/orders")
    public ResponseEntity<?> placeOrder(@RequestBody PlaceOrderRequest req) {
        try {
            Order o = orderService.placeOrder(req.customerId, req.restaurantId, req.items);
            OrderResponse r = toResponse(o);
            return ResponseEntity.status(201).body(r);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<?> getOrder(@PathVariable Long id) {
        try {
            Order o = orderService.getOrder(id);
            return ResponseEntity.ok(toResponse(o));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(404).body(java.util.Map.of("error", ex.getMessage()));
        }
    }

    private OrderResponse toResponse(Order o) {
        OrderResponse r = new OrderResponse();
        r.id = o.id;
        r.customerId = o.customer != null ? o.customer.id : null;
        r.restaurantId = o.restaurant != null ? o.restaurant.id : null;
        r.status = o.status != null ? o.status.name() : null;
        r.totalPrice = o.totalPrice;
        r.createdAt = o.createdAt;
        r.items = o.items.stream().map(this::toItemResponse).collect(Collectors.toList());
        return r;
    }

    private OrderItemResponse toItemResponse(OrderItem i) {
        OrderItemResponse r = new OrderItemResponse();
        r.id = i.id;
        r.menuItemId = i.menuItemId;
        r.itemName = i.itemName;
        r.unitPrice = i.unitPrice;
        r.quantity = i.quantity;
        r.specialInstructions = i.specialInstructions;
        return r;
    }
}
