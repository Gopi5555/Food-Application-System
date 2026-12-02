package com.fooddelivery.order.model;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.math.BigDecimal;

// Stored in its own table (order_items) as part of an Order.
// Name and price are copied at order time (a snapshot), so later
// menu price changes do not alter past orders.
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
	private Long foodId;
	private String foodName;
	private int quantity;
	private BigDecimal unitPrice;
}
