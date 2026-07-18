package com.foodapp.service;

import com.foodapp.dto.RestaurantDtos.MenuItemRequest;
import com.foodapp.exception.ApiExceptions.ResourceNotFoundException;
import com.foodapp.model.MenuItem;
import com.foodapp.model.Restaurant;
import com.foodapp.model.User;
import com.foodapp.repository.MenuItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantService restaurantService;

    public MenuItemService(MenuItemRepository menuItemRepository, RestaurantService restaurantService) {
        this.menuItemRepository = menuItemRepository;
        this.restaurantService = restaurantService;
    }

    public List<MenuItem> getMenuForRestaurant(Long restaurantId) {
        return menuItemRepository.findByRestaurantIdAndAvailableTrue(restaurantId);
    }

    public MenuItem getById(Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + id));
    }

    public MenuItem addItem(Long restaurantId, MenuItemRequest request, User owner) {
        Restaurant restaurant = restaurantService.getById(restaurantId);
        restaurantService.assertOwnership(restaurant, owner);

        MenuItem item = new MenuItem();
        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setCategory(request.getCategory());
        item.setImageUrl(request.getImageUrl());
        item.setAvailable(request.getAvailable() == null || request.getAvailable());
        item.setRestaurant(restaurant);

        return menuItemRepository.save(item);
    }

    public MenuItem updateItem(Long itemId, MenuItemRequest request, User owner) {
        MenuItem item = getById(itemId);
        restaurantService.assertOwnership(item.getRestaurant(), owner);

        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setCategory(request.getCategory());
        item.setImageUrl(request.getImageUrl());
        if (request.getAvailable() != null) {
            item.setAvailable(request.getAvailable());
        }

        return menuItemRepository.save(item);
    }

    public void deleteItem(Long itemId, User owner) {
        MenuItem item = getById(itemId);
        restaurantService.assertOwnership(item.getRestaurant(), owner);
        item.setAvailable(false); // soft delete so past order history stays valid
        menuItemRepository.save(item);
    }
}
