package com.foodapp.controller;

import com.foodapp.dto.OrderDtos.PaymentRequest;
import com.foodapp.model.Payment;
import com.foodapp.security.UserPrincipal;
import com.foodapp.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/{orderId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Payment> pay(@PathVariable Long orderId,
                                        @Valid @RequestBody PaymentRequest request,
                                        @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(
                paymentService.processPayment(orderId, request.getPaymentMethod(), principal.getUser()));
    }
}
