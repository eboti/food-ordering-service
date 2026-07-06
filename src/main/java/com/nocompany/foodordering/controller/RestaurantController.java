package com.nocompany.foodordering.controller;

import com.nocompany.foodordering.dto.MenuItemDto;
import com.nocompany.foodordering.dto.RestaurantDto;
import com.nocompany.foodordering.service.RestaurantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/restaurants")
public class RestaurantController {
    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public ResponseEntity<List<RestaurantDto>> list() {
        return ResponseEntity.ok(restaurantService.listAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(restaurantService.getById(id));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(404).body(java.util.Map.of("error", "not_found"));
        }
    }

    @GetMapping("/{id}/menu")
    public ResponseEntity<?> menu(@PathVariable Long id) {
        try {
            List<MenuItemDto> menu = restaurantService.getMenu(id);
            return ResponseEntity.ok(menu);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(404).body(java.util.Map.of("error", "not_found"));
        }
    }
}
