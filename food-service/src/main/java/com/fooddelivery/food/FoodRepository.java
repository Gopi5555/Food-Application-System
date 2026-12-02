package com.fooddelivery.food;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodRepository extends JpaRepository<Food, Long> {
    // Spring Data JPA builds the query from the method name
    List<Food> findByRestaurantId(Long restaurantId);
}
