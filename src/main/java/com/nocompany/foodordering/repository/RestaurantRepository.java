package com.nocompany.foodordering.repository;

import com.nocompany.foodordering.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
}
