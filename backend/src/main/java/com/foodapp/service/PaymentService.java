package com.foodapp.service;

import com.foodapp.exception.ApiExceptions.BadRequestException;
import com.foodapp.exception.ApiExceptions.UnauthorizedActionException;
import com.foodapp.model.Order;
import com.foodapp.model.Payment;
import com.foodapp.model.PaymentStatus;
import com.foodapp.model.User;
import com.foodapp.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderService orderService;

    public PaymentService(PaymentRepository paymentRepository, OrderService orderService) {
        this.paymentRepository = paymentRepository;
        this.orderService = orderService;
    }

    // Simulates a payment gateway call. In a real system this would integrate
    // with Razorpay / Stripe / PayPal etc. and verify a signed callback instead
    // of trusting the client directly.
    public Payment processPayment(Long orderId, String paymentMethod, User customer) {
        Order order = orderService.getById(orderId);

        if (!order.getCustomer().getId().equals(customer.getId())) {
            throw new UnauthorizedActionException("This order does not belong to you");
        }

        if (paymentRepository.findByOrder(order).isPresent()) {
            throw new BadRequestException("Payment already recorded for this order");
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(paymentMethod);
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        payment.setTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());

        return paymentRepository.save(payment);
    }

    public Payment getForOrder(Order order) {
        return paymentRepository.findByOrder(order)
                .orElseThrow(() -> new BadRequestException("No payment found for this order"));
    }
}
