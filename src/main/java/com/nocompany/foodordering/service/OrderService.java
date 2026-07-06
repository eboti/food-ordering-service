package com.nocompany.foodordering.service;

import com.nocompany.foodordering.dto.OrderItemRequest;
import com.nocompany.foodordering.model.*;
import com.nocompany.foodordering.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.stream.Collectors;

import com.nocompany.foodordering.dto.OrderResponse;
import com.nocompany.foodordering.dto.OrderItemResponse;

@Service
public class OrderService {
    private final CustomerRepository customers;
    private final RestaurantRepository restaurants;
    private final MenuItemRepository menuItems;
    private final OrderRepository orders;

    public OrderService(CustomerRepository customers, RestaurantRepository restaurants, MenuItemRepository menuItems, OrderRepository orders) {
        this.customers = customers;
        this.restaurants = restaurants;
        this.menuItems = menuItems;
        this.orders = orders;
    }

    public Order placeOrder(Long customerId, Long restaurantId, java.util.List<OrderItemRequest> itemsReq) {
        Customer customer = customers.findById(customerId).orElseThrow(() -> new IllegalArgumentException("customer_not_found"));
        Restaurant restaurant = restaurants.findById(restaurantId).orElseThrow(() -> new IllegalArgumentException("restaurant_not_found"));

        Order order = new Order();
        order.customer = customer;
        order.restaurant = restaurant;

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest ir : itemsReq) {
            MenuItem mi = menuItems.findById(ir.itemId).orElseThrow(() -> new IllegalArgumentException("menu_item_not_found:" + ir.itemId));
            OrderItem oi = new OrderItem();
            oi.order = order;
            oi.menuItemId = mi.id;
            oi.itemName = mi.name;
            oi.unitPrice = mi.price;
            oi.quantity = ir.quantity == null ? 1 : ir.quantity;
            oi.specialInstructions = ir.specialInstructions;
            order.items.add(oi);
            total = total.add(mi.price.multiply(new BigDecimal(oi.quantity)));
        }

        order.totalPrice = total;
        return orders.save(order);
    }

    public Order getOrder(Long id) {
        return orders.findById(id).orElseThrow(() -> new IllegalArgumentException("order_not_found"));
    }

    public OrderResponse toResponse(Order o) {
        OrderResponse r = new OrderResponse();
        r.id = o.id;
        r.customerId = o.customer != null ? o.customer.id : null;
        r.restaurantId = o.restaurant != null ? o.restaurant.id : null;
        r.status = o.status != null ? o.status.name() : null;
        r.totalPrice = o.totalPrice;
        r.createdAt = o.createdAt;
        r.items = o.items.stream().map(i -> {
            OrderItemResponse ir = new OrderItemResponse();
            ir.id = i.id;
            ir.menuItemId = i.menuItemId;
            ir.itemName = i.itemName;
            ir.unitPrice = i.unitPrice;
            ir.quantity = i.quantity;
            ir.specialInstructions = i.specialInstructions;
            return ir;
        }).collect(Collectors.toList());
        return r;
    }
}
