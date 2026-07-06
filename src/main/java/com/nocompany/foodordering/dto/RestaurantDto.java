package com.nocompany.foodordering.dto;

import java.util.List;

public class RestaurantDto {
    public Long id;
    public String name;
    public String description;
    public List<MenuItemDto> menu;

    public RestaurantDto() {}
}
