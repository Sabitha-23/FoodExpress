package com.foodapp.repository;

import com.foodapp.model.Order;
import com.foodapp.model.Restaurant;
import com.foodapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerOrderByOrderDateDesc(User customer);
    List<Order> findByRestaurantOrderByOrderDateDesc(Restaurant restaurant);
}
