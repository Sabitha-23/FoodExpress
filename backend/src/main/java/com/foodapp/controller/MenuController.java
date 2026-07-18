package com.foodapp.controller;

import com.foodapp.dto.RestaurantDtos.MenuItemRequest;
import com.foodapp.model.MenuItem;
import com.foodapp.security.UserPrincipal;
import com.foodapp.service.MenuItemService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class MenuController {

    private final MenuItemService menuItemService;

    public MenuController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    @GetMapping("/restaurants/{restaurantId}/menu")
    public ResponseEntity<List<MenuItem>> getMenu(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(menuItemService.getMenuForRestaurant(restaurantId));
    }

    @PostMapping("/restaurants/{restaurantId}/menu")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<MenuItem> addItem(@PathVariable Long restaurantId,
                                             @Valid @RequestBody MenuItemRequest request,
                                             @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(menuItemService.addItem(restaurantId, request, principal.getUser()));
    }

    @PutMapping("/menu/{itemId}")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<MenuItem> updateItem(@PathVariable Long itemId,
                                                @Valid @RequestBody MenuItemRequest request,
                                                @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(menuItemService.updateItem(itemId, request, principal.getUser()));
    }

    @DeleteMapping("/menu/{itemId}")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<Void> deleteItem(@PathVariable Long itemId,
                                            @AuthenticationPrincipal UserPrincipal principal) {
        menuItemService.deleteItem(itemId, principal.getUser());
        return ResponseEntity.noContent().build();
    }
}
