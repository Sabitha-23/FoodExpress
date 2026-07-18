package com.foodapp.controller;

import com.foodapp.dto.OrderDtos.FeedbackRequest;
import com.foodapp.model.Feedback;
import com.foodapp.security.UserPrincipal;
import com.foodapp.service.FeedbackService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Feedback> addFeedback(@Valid @RequestBody FeedbackRequest request,
                                                 @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(feedbackService.addFeedback(
                request.getRestaurantId(), request.getOrderId(), request.getRating(),
                request.getComment(), principal.getUser()));
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<Feedback>> getForRestaurant(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(feedbackService.getForRestaurant(restaurantId));
    }
}
