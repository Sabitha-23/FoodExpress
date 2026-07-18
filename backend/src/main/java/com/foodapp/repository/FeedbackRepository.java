package com.foodapp.repository;

import com.foodapp.model.Feedback;
import com.foodapp.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findByRestaurantOrderByCreatedDateDesc(Restaurant restaurant);
}
