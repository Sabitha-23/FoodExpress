package com.foodapp.service;

import com.foodapp.dto.RestaurantDtos.RestaurantRequest;
import com.foodapp.exception.ApiExceptions.ResourceNotFoundException;
import com.foodapp.exception.ApiExceptions.UnauthorizedActionException;
import com.foodapp.model.Restaurant;
import com.foodapp.model.User;
import com.foodapp.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    public List<Restaurant> getAllActive() {
        return restaurantRepository.findByActiveTrue();
    }

    public List<Restaurant> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAllActive();
        }
        return restaurantRepository.findByNameContainingIgnoreCaseOrCuisineTypeContainingIgnoreCase(keyword, keyword);
    }

    public Restaurant getById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
    }

    public List<Restaurant> getMyRestaurants(User owner) {
        return restaurantRepository.findByOwner(owner);
    }

    public Restaurant create(RestaurantRequest request, User owner) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setDescription(request.getDescription());
        restaurant.setAddress(request.getAddress());
        restaurant.setCuisineType(request.getCuisineType());
        restaurant.setImageUrl(request.getImageUrl());
        restaurant.setOwner(owner);
        return restaurantRepository.save(restaurant);
    }

    public Restaurant update(Long id, RestaurantRequest request, User owner) {
        Restaurant restaurant = getById(id);
        assertOwnership(restaurant, owner);

        restaurant.setName(request.getName());
        restaurant.setDescription(request.getDescription());
        restaurant.setAddress(request.getAddress());
        restaurant.setCuisineType(request.getCuisineType());
        restaurant.setImageUrl(request.getImageUrl());
        return restaurantRepository.save(restaurant);
    }

    public void delete(Long id, User owner) {
        Restaurant restaurant = getById(id);
        assertOwnership(restaurant, owner);
        restaurant.setActive(false); // soft delete to preserve order history
        restaurantRepository.save(restaurant);
    }

    public void assertOwnership(Restaurant restaurant, User owner) {
        if (!restaurant.getOwner().getId().equals(owner.getId())) {
            throw new UnauthorizedActionException("You do not own this restaurant");
        }
    }
}
