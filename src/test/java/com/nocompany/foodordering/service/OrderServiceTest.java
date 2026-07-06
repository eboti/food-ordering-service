package com.nocompany.foodordering.service;

import com.nocompany.foodordering.dto.OrderItemRequest;
import com.nocompany.foodordering.model.*;
import com.nocompany.foodordering.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private MenuItemRepository menuItemRepository;

    @Mock
    private OrderRepository orderRepository;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(customerRepository, restaurantRepository, menuItemRepository, orderRepository);
    }

    @Test
    void testPlaceOrderSuccessfully() {
        Long customerId = 1L;
        Long restaurantId = 1L;

        Customer customer = new Customer();
        customer.id = customerId;
        customer.username = "testuser";

        Restaurant restaurant = new Restaurant();
        restaurant.id = restaurantId;
        restaurant.name = "Test Restaurant";

        MenuItem menuItem = new MenuItem();
        menuItem.id = 1L;
        menuItem.name = "Pizza";
        menuItem.price = new BigDecimal("10.00");

        OrderItemRequest itemRequest = new OrderItemRequest();
        itemRequest.itemId = 1L;
        itemRequest.quantity = 2;
        itemRequest.specialInstructions = "No onions";

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.of(restaurant));
        when(menuItemRepository.findById(1L)).thenReturn(Optional.of(menuItem));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.id = 1L;
            return o;
        });

        Order result = orderService.placeOrder(customerId, restaurantId, List.of(itemRequest));

        assertNotNull(result);
        assertEquals(customerId, result.customer.id);
        assertEquals(restaurantId, result.restaurant.id);
        assertEquals(new BigDecimal("20.00"), result.totalPrice);
        assertEquals(1, result.items.size());
        assertEquals("No onions", result.items.get(0).specialInstructions);

        verify(customerRepository).findById(customerId);
        verify(restaurantRepository).findById(restaurantId);
        verify(menuItemRepository).findById(1L);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void testPlaceOrderThrowsExceptionWhenCustomerNotFound() {
        Long customerId = 999L;
        Long restaurantId = 1L;

        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                orderService.placeOrder(customerId, restaurantId, List.of()),
                "Should throw IllegalArgumentException when customer not found"
        );

        verify(customerRepository).findById(customerId);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void testPlaceOrderThrowsExceptionWhenRestaurantNotFound() {
        Long customerId = 1L;
        Long restaurantId = 999L;

        Customer customer = new Customer();
        customer.id = customerId;

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                orderService.placeOrder(customerId, restaurantId, List.of()),
                "Should throw IllegalArgumentException when restaurant not found"
        );

        verify(restaurantRepository).findById(restaurantId);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void testPlaceOrderThrowsExceptionWhenMenuItemNotFound() {
        Long customerId = 1L;
        Long restaurantId = 1L;

        Customer customer = new Customer();
        customer.id = customerId;

        Restaurant restaurant = new Restaurant();
        restaurant.id = restaurantId;

        OrderItemRequest itemRequest = new OrderItemRequest();
        itemRequest.itemId = 999L;
        itemRequest.quantity = 1;

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.of(restaurant));
        when(menuItemRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                orderService.placeOrder(customerId, restaurantId, List.of(itemRequest)),
                "Should throw IllegalArgumentException when menu item not found"
        );

        verify(menuItemRepository).findById(999L);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void testGetOrderSuccessfully() {
        Long orderId = 1L;

        Order order = new Order();
        order.id = orderId;
        order.status = OrderStatus.RECEIVED;

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        Order result = orderService.getOrder(orderId);

        assertNotNull(result);
        assertEquals(orderId, result.id);
        assertEquals(OrderStatus.RECEIVED, result.status);

        verify(orderRepository).findById(orderId);
    }

    @Test
    void testGetOrderThrowsExceptionWhenNotFound() {
        Long orderId = 999L;

        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                orderService.getOrder(orderId),
                "Should throw IllegalArgumentException when order not found"
        );

        verify(orderRepository).findById(orderId);
    }

    @Test
    void testToResponse() {
        Order order = new Order();
        order.id = 1L;

        Customer customer = new Customer();
        customer.id = 1L;
        order.customer = customer;

        Restaurant restaurant = new Restaurant();
        restaurant.id = 1L;
        order.restaurant = restaurant;

        order.status = OrderStatus.DELIVERED;
        order.totalPrice = new BigDecimal("20.00");
        order.items = new ArrayList<>();

        var response = orderService.toResponse(order);

        assertNotNull(response);
        assertEquals(1L, response.id);
        assertEquals(1L, response.customerId);
        assertEquals(1L, response.restaurantId);
        assertEquals("DELIVERED", response.status);
        assertEquals(new BigDecimal("20.00"), response.totalPrice);
    }
}
