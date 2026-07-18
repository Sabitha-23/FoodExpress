package com.foodapp.service;

import com.foodapp.exception.ApiExceptions.BadRequestException;
import com.foodapp.model.Feedback;
import com.foodapp.model.Order;
import com.foodapp.model.Restaurant;
import com.foodapp.model.User;
import com.foodapp.repository.FeedbackRepository;
import com.foodapp.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final RestaurantRepository restaurantRepository;
    private final RestaurantService restaurantService;
    private final OrderService orderService;

    public FeedbackService(FeedbackRepository feedbackRepository,
                            RestaurantRepository restaurantRepository,
                            RestaurantService restaurantService,
                            OrderService orderService) {
        this.feedbackRepository = feedbackRepository;
        this.restaurantRepository = restaurantRepository;
        this.restaurantService = restaurantService;
        this.orderService = orderService;
    }

    public Feedback addFeedback(Long restaurantId, Long orderId, int rating, String comment, User customer) {
        if (rating < 1 || rating > 5) {
            throw new BadRequestException("Rating must be between 1 and 5");
        }

        Restaurant restaurant = restaurantService.getById(restaurantId);

        Feedback feedback = new Feedback();
        feedback.setCustomer(customer);
        feedback.setRestaurant(restaurant);
        feedback.setRating(rating);
        feedback.setComment(comment);

        if (orderId != null) {
            Order order = orderService.getByIdForCustomer(orderId, customer);
            feedback.setOrder(order);
        }

        Feedback saved = feedbackRepository.save(feedback);
        recalculateRating(restaurant);
        return saved;
    }

    public List<Feedback> getForRestaurant(Long restaurantId) {
        Restaurant restaurant = restaurantService.getById(restaurantId);
        return feedbackRepository.findByRestaurantOrderByCreatedDateDesc(restaurant);
    }

    private void recalculateRating(Restaurant restaurant) {
        List<Feedback> all = feedbackRepository.findByRestaurantOrderByCreatedDateDesc(restaurant);
        double avg = all.stream().mapToInt(Feedback::getRating).average().orElse(0.0);
        restaurant.setRating(Math.round(avg * 10.0) / 10.0);
        restaurantRepository.save(restaurant);
    }
}
