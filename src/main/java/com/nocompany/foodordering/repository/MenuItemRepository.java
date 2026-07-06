package com.nocompany.foodordering.repository;

import com.nocompany.foodordering.model.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
}
