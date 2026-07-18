package com.foodapp.repository;

import com.foodapp.model.MenuItem;
import com.foodapp.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findByRestaurant(Restaurant restaurant);
    List<MenuItem> findByRestaurantIdAndAvailableTrue(Long restaurantId);
}
