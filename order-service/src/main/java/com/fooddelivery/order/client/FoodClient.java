package com.fooddelivery.order.client;

import com.fooddelivery.order.dto.FoodDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "food-service")
public interface FoodClient {
    @GetMapping("/foods/{id}")
    FoodDto getFood(@PathVariable("id") Long id);
}
