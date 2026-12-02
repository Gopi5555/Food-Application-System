package com.fooddelivery.food;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "foods")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Food {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String name;
	private BigDecimal price;
	private boolean available;
	// Only the ID of the restaurant is stored (no foreign key across databases).
	// Each microservice owns its own database.
	private Long restaurantId;
}
