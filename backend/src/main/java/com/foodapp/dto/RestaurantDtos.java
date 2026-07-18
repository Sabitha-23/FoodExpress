package com.foodapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

public class RestaurantDtos {

    @Getter
    @Setter
    public static class RestaurantRequest {
        @NotBlank
        private String name;
        private String description;
        private String address;
        private String cuisineType;
        private String imageUrl;
    }

    @Getter
    @Setter
    public static class MenuItemRequest {
        @NotBlank
        private String name;
        private String description;
        @NotNull
        private BigDecimal price;
        private String category;
        private String imageUrl;
        private Boolean available;
    }
}
