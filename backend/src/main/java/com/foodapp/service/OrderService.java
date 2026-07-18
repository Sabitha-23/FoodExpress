package com.foodapp.service;

import com.foodapp.dto.OrderDtos.OrderItemRequest;
import com.foodapp.dto.OrderDtos.PlaceOrderRequest;
import com.foodapp.exception.ApiExceptions.BadRequestException;
import com.foodapp.exception.ApiExceptions.ResourceNotFoundException;
import com.foodapp.exception.ApiExceptions.UnauthorizedActionException;
import com.foodapp.model.*;
import com.foodapp.repository.MenuItemRepository;
import com.foodapp.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;
    private final RestaurantService restaurantService;

    public OrderService(OrderRepository orderRepository,
                         MenuItemRepository menuItemRepository,
                         RestaurantService restaurantService) {
        this.orderRepository = orderRepository;
        this.menuItemRepository = menuItemRepository;
        this.restaurantService = restaurantService;
    }

    @Transactional
    public Order placeOrder(PlaceOrderRequest request, User customer) {
        Restaurant restaurant = restaurantService.getById(request.getRestaurantId());

        Order order = new Order();
        order.setCustomer(customer);
        order.setRestaurant(restaurant);
        order.setDeliveryAddress(
                request.getDeliveryAddress() != null ? request.getDeliveryAddress() : customer.getAddress());
        order.setStatus(OrderStatus.PLACED);

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : request.getItems()) {
            MenuItem menuItem = menuItemRepository.findById(itemReq.getMenuItemId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Menu item not found with id: " + itemReq.getMenuItemId()));

            if (!menuItem.getRestaurant().getId().equals(restaurant.getId())) {
                throw new BadRequestException("Menu item " + menuItem.getId() + " does not belong to this restaurant");
            }
            if (!menuItem.isAvailable()) {
                throw new BadRequestException("Menu item '" + menuItem.getName() + "' is currently unavailable");
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setMenuItem(menuItem);
            orderItem.setQuantity(itemReq.getQuantity());
            orderItem.setPrice(menuItem.getPrice());

            total = total.add(menuItem.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())));
            order.getOrderItems().add(orderItem);
        }

        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    public List<Order> getMyOrders(User customer) {
        return orderRepository.findByCustomerOrderByOrderDateDesc(customer);
    }

    public List<Order> getOrdersForRestaurant(Long restaurantId, User owner) {
        Restaurant restaurant = restaurantService.getById(restaurantId);
        restaurantService.assertOwnership(restaurant, owner);
        return orderRepository.findByRestaurantOrderByOrderDateDesc(restaurant);
    }

    public Order getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    public Order getByIdForCustomer(Long id, User customer) {
        Order order = getById(id);
        if (!order.getCustomer().getId().equals(customer.getId())) {
            throw new UnauthorizedActionException("This order does not belong to you");
        }
        return order;
    }

    public Order cancelOrder(Long orderId, User customer) {
        Order order = getByIdForCustomer(orderId, customer);

        if (order.getStatus() == OrderStatus.OUT_FOR_DELIVERY
                || order.getStatus() == OrderStatus.DELIVERED
                || order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException(
                    "This order can no longer be cancelled (current status: " + order.getStatus() + ")");
        }

        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }

    public Order updateStatus(Long orderId, String statusStr, User owner) {
        Order order = getById(orderId);
        restaurantService.assertOwnership(order.getRestaurant(), owner);

        OrderStatus newStatus;
        try {
            newStatus = OrderStatus.valueOf(statusStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid order status: " + statusStr);
        }

        order.setStatus(newStatus);
        return orderRepository.save(order);
    }
}
