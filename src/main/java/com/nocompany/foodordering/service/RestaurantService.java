package com.nocompany.foodordering.service;

import com.nocompany.foodordering.dto.MenuItemDto;
import com.nocompany.foodordering.dto.RestaurantDto;
import com.nocompany.foodordering.model.MenuItem;
import com.nocompany.foodordering.model.Restaurant;
import com.nocompany.foodordering.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantService {
    private final RestaurantRepository restaurants;

    public RestaurantService(RestaurantRepository restaurants) {
        this.restaurants = restaurants;
    }

    public List<RestaurantDto> listAll() {
        return restaurants.findAll().stream().map(this::toDtoNoMenu).collect(Collectors.toList());
    }

    public RestaurantDto getById(Long id) {
        Restaurant r = restaurants.findById(id).orElseThrow(() -> new IllegalArgumentException("not_found"));
        RestaurantDto dto = new RestaurantDto();
        dto.id = r.id;
        dto.name = r.name;
        dto.description = r.description;
        dto.menu = r.menu.stream().map(this::menuToDto).collect(Collectors.toList());
        return dto;
    }

    public List<MenuItemDto> getMenu(Long id) {
        Restaurant r = restaurants.findById(id).orElseThrow(() -> new IllegalArgumentException("not_found"));
        return r.menu.stream().map(this::menuToDto).collect(Collectors.toList());
    }

    private RestaurantDto toDtoNoMenu(Restaurant r) {
        RestaurantDto dto = new RestaurantDto();
        dto.id = r.id;
        dto.name = r.name;
        dto.description = r.description;
        dto.menu = null;
        return dto;
    }

    private MenuItemDto menuToDto(MenuItem m) {
        MenuItemDto d = new MenuItemDto();
        d.id = m.id;
        d.name = m.name;
        d.description = m.description;
        d.price = m.price;
        return d;
    }
}
