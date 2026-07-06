package com.nocompany.foodordering.service;

import com.nocompany.foodordering.dto.MenuItemDto;
import com.nocompany.foodordering.dto.RestaurantDto;
import com.nocompany.foodordering.model.MenuItem;
import com.nocompany.foodordering.model.Restaurant;
import com.nocompany.foodordering.repository.RestaurantRepository;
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
class RestaurantServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    private RestaurantService restaurantService;

    @BeforeEach
    void setUp() {
        restaurantService = new RestaurantService(restaurantRepository);
    }

    @Test
    void testListAllRestaurants() {
        Restaurant restaurant1 = new Restaurant();
        restaurant1.id = 1L;
        restaurant1.name = "Restaurant 1";
        restaurant1.description = "Description 1";
        restaurant1.menu = new ArrayList<>();

        Restaurant restaurant2 = new Restaurant();
        restaurant2.id = 2L;
        restaurant2.name = "Restaurant 2";
        restaurant2.description = "Description 2";
        restaurant2.menu = new ArrayList<>();

        when(restaurantRepository.findAll()).thenReturn(List.of(restaurant1, restaurant2));

        List<RestaurantDto> result = restaurantService.listAll();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Restaurant 1", result.get(0).name);
        assertEquals("Restaurant 2", result.get(1).name);
        assertNull(result.get(0).menu);
        assertNull(result.get(1).menu);

        verify(restaurantRepository).findAll();
    }

    @Test
    void testListAllRestaurantsEmpty() {
        when(restaurantRepository.findAll()).thenReturn(List.of());

        List<RestaurantDto> result = restaurantService.listAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(restaurantRepository).findAll();
    }

    @Test
    void testGetByIdSuccessfully() {
        Long restaurantId = 1L;

        MenuItem menuItem1 = new MenuItem();
        menuItem1.id = 1L;
        menuItem1.name = "Pizza";
        menuItem1.description = "Delicious pizza";
        menuItem1.price = new BigDecimal("10.00");

        MenuItem menuItem2 = new MenuItem();
        menuItem2.id = 2L;
        menuItem2.name = "Pasta";
        menuItem2.description = "Creamy pasta";
        menuItem2.price = new BigDecimal("12.00");

        Restaurant restaurant = new Restaurant();
        restaurant.id = restaurantId;
        restaurant.name = "Test Restaurant";
        restaurant.description = "Test Description";
        restaurant.menu = List.of(menuItem1, menuItem2);

        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.of(restaurant));

        RestaurantDto result = restaurantService.getById(restaurantId);

        assertNotNull(result);
        assertEquals(restaurantId, result.id);
        assertEquals("Test Restaurant", result.name);
        assertEquals("Test Description", result.description);
        assertEquals(2, result.menu.size());
        assertEquals("Pizza", result.menu.get(0).name);
        assertEquals(new BigDecimal("10.00"), result.menu.get(0).price);

        verify(restaurantRepository).findById(restaurantId);
    }

    @Test
    void testGetByIdThrowsExceptionWhenNotFound() {
        Long restaurantId = 999L;

        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                restaurantService.getById(restaurantId),
                "Should throw IllegalArgumentException when restaurant not found"
        );

        verify(restaurantRepository).findById(restaurantId);
    }

    @Test
    void testGetMenuSuccessfully() {
        Long restaurantId = 1L;

        MenuItem menuItem1 = new MenuItem();
        menuItem1.id = 1L;
        menuItem1.name = "Pizza";
        menuItem1.description = "Delicious pizza";
        menuItem1.price = new BigDecimal("10.00");

        MenuItem menuItem2 = new MenuItem();
        menuItem2.id = 2L;
        menuItem2.name = "Burger";
        menuItem2.description = "Juicy burger";
        menuItem2.price = new BigDecimal("8.00");

        Restaurant restaurant = new Restaurant();
        restaurant.id = restaurantId;
        restaurant.menu = List.of(menuItem1, menuItem2);

        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.of(restaurant));

        List<MenuItemDto> result = restaurantService.getMenu(restaurantId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Pizza", result.get(0).name);
        assertEquals("Burger", result.get(1).name);
        assertEquals(new BigDecimal("10.00"), result.get(0).price);
        assertEquals(new BigDecimal("8.00"), result.get(1).price);

        verify(restaurantRepository).findById(restaurantId);
    }

    @Test
    void testGetMenuThrowsExceptionWhenRestaurantNotFound() {
        Long restaurantId = 999L;

        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                restaurantService.getMenu(restaurantId),
                "Should throw IllegalArgumentException when restaurant not found"
        );

        verify(restaurantRepository).findById(restaurantId);
    }

    @Test
    void testGetMenuEmpty() {
        Long restaurantId = 1L;

        Restaurant restaurant = new Restaurant();
        restaurant.id = restaurantId;
        restaurant.menu = new ArrayList<>();

        when(restaurantRepository.findById(restaurantId)).thenReturn(Optional.of(restaurant));

        List<MenuItemDto> result = restaurantService.getMenu(restaurantId);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(restaurantRepository).findById(restaurantId);
    }
}
