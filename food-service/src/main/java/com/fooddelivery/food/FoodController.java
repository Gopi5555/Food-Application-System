package com.fooddelivery.food;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/foods")
@RequiredArgsConstructor
public class FoodController {

    private final FoodRepository repo;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Food create(@RequestBody Food f) {
        return repo.save(f);
    }

    @GetMapping
    public List<Food> all() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Food get(@PathVariable Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Food not found"));
    }

    @GetMapping("/restaurant/{restaurantId}")
    public List<Food> byRestaurant(@PathVariable Long restaurantId) {
        return repo.findByRestaurantId(restaurantId);
    }

    @PutMapping("/{id}")
    public Food update(@PathVariable Long id, @RequestBody Food in) {
        Food f = get(id);
        f.setName(in.getName());
        f.setPrice(in.getPrice());
        f.setAvailable(in.isAvailable());
        return repo.save(f);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        repo.deleteById(id);
    }
}
