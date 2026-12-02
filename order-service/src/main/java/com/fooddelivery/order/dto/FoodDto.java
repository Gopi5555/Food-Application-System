package com.fooddelivery.order.dto;

import java.math.BigDecimal;

public record FoodDto(Long id, String name, BigDecimal price, boolean available, Long restaurantId) { }
