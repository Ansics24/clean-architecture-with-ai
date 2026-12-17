package com.example.orderapp.menu;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "dish")
public class Dish {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true, length = 100)
	private String name;

	@Column(name = "price_cents", nullable = false)
	private int priceCents;

	// Drinks get the happy hour discount, see HappyHourPricing.
	@Column(nullable = false)
	private boolean drink;

	protected Dish() {
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public int getPriceCents() {
		return priceCents;
	}

	public boolean isDrink() {
		return drink;
	}
}
