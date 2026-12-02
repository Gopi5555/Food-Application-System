package com.fooddelivery.order.controller;

import com.fooddelivery.order.dto.OrderRequest;
import com.fooddelivery.order.model.Order;
import com.fooddelivery.order.model.OrderStatus;
import com.fooddelivery.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

	private final OrderService service;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Order place(@RequestBody OrderRequest request) {
		return service.placeOrder(request);
	}

	@GetMapping("/{id}")
	public Order get(@PathVariable Long id) {
		return service.getOrder(id);
	}

	@GetMapping("/user/{userId}")
	public List<Order> byUser(@PathVariable Long userId) {
		return service.getOrdersByUser(userId);
	}

	@PatchMapping("/{id}/status")
	public Order updateStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
		return service.updateStatus(id, status);
	}
}
