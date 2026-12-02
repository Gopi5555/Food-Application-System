package com.fooddelivery.order.dto;

import java.util.List;

public record OrderRequest(Long userId, Long restaurantId, List<ItemRequest> items) {
    public record ItemRequest(Long foodId, int quantity) { }
}
