package com.foodapp.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

public class OrderDtos {

    @Getter
    @Setter
    public static class OrderItemRequest {
        @NotNull
        private Long menuItemId;

        @Min(1)
        private int quantity;
    }

    @Getter
    @Setter
    public static class PlaceOrderRequest {
        @NotNull
        private Long restaurantId;

        @NotEmpty
        private List<OrderItemRequest> items;

        private String deliveryAddress;
    }

    @Getter
    @Setter
    public static class UpdateStatusRequest {
        @NotNull
        private String status; // matches OrderStatus enum name
    }

    @Getter
    @Setter
    public static class PaymentRequest {
        @NotNull
        private String paymentMethod; // CARD, UPI, COD, WALLET
    }

    @Getter
    @Setter
    public static class FeedbackRequest {
        @NotNull
        private Long restaurantId;
        private Long orderId;
        @Min(1)
        private int rating;
        private String comment;
    }
}
