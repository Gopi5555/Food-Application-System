package com.fooddelivery.order.service;

import com.fooddelivery.order.client.FoodClient;
import com.fooddelivery.order.client.RestaurantClient;
import com.fooddelivery.order.client.UserClient;
import com.fooddelivery.order.dto.FoodDto;
import com.fooddelivery.order.dto.OrderRequest;
import com.fooddelivery.order.dto.RestaurantDto;
import com.fooddelivery.order.model.Order;
import com.fooddelivery.order.model.OrderItem;
import com.fooddelivery.order.model.OrderStatus;
import com.fooddelivery.order.repo.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository repo;
    private final UserClient userClient;
    private final RestaurantClient restaurantClient;
    private final FoodClient foodClient;

    @Transactional
    public Order placeOrder(OrderRequest req) {
        if (req.items() == null || req.items().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        // 1. Validate the user (throws FeignException.NotFound if the user does not exist)
        userClient.getUser(req.userId());

        // 2. Validate the restaurant
        RestaurantDto restaurant = restaurantClient.getRestaurant(req.restaurantId());
        if (!restaurant.open()) {
            throw new IllegalArgumentException("Restaurant '" + restaurant.name() + "' is closed");
        }

        // 3. Fetch every food item, validate it, and calculate the total
        List<OrderItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (OrderRequest.ItemRequest line : req.items()) {
            if (line.quantity() <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than 0");
            }
            FoodDto food = foodClient.getFood(line.foodId());

            if (!food.available()) {
                throw new IllegalArgumentException("'" + food.name() + "' is not available");
            }
            if (!restaurant.id().equals(food.restaurantId())) {
                throw new IllegalArgumentException("'" + food.name() + "' does not belong to this restaurant");
            }

            items.add(new OrderItem(food.id(), food.name(), line.quantity(), food.price()));
            total = total.add(food.price().multiply(BigDecimal.valueOf(line.quantity())));
        }

        // 4. Save the order in the order-service database
        Order order = new Order();
        order.setUserId(req.userId());
        order.setRestaurantId(req.restaurantId());
        order.setItems(items);
        order.setTotalAmount(total);
        return repo.save(order);
    }

    public Order getOrder(Long id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
    }

    public List<Order> getOrdersByUser(Long userId) {
        return repo.findByUserId(userId);
    }

    @Transactional
    public Order updateStatus(Long id, OrderStatus status) {
        Order order = getOrder(id);
        order.setStatus(status);
        return repo.save(order);
    }
}
