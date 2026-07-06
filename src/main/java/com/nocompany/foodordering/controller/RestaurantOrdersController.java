package com.nocompany.foodordering.controller;

import com.nocompany.foodordering.dto.OrderResponse;
import com.nocompany.foodordering.dto.UpdateOrderStatusRequest;
import com.nocompany.foodordering.model.Order;
import com.nocompany.foodordering.model.OrderStatus;
import com.nocompany.foodordering.service.OrderService;
import com.nocompany.foodordering.repository.OrderRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
public class RestaurantOrdersController {
    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public RestaurantOrdersController(OrderRepository orderRepository, OrderService orderService) {
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    @GetMapping("/orders")
    public ResponseEntity<?> listForRestaurant(@RequestParam(required = false) Long restaurantId) {
        if (restaurantId == null) return ResponseEntity.badRequest().body(java.util.Map.of("error", "restaurantId_required"));
        List<Order> orders = orderRepository.findByRestaurantId(restaurantId);
        List<OrderResponse> resp = orders.stream().map(orderService::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(resp);
    }

    @PatchMapping("/orders/{id}")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody UpdateOrderStatusRequest req) {
        try {
            Order o = orderRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("order_not_found"));
            OrderStatus s = OrderStatus.valueOf(req.status.toUpperCase());
            o.status = s;
            orderRepository.save(o);
            return ResponseEntity.ok(java.util.Map.of("status", o.status.name()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", ex.getMessage()));
        }
    }
}
