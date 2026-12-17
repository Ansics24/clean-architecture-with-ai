package com.example.orderapp.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "dish")
class DishEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false)
	private int priceCents;

	@Column(nullable = false)
	private boolean drink;

	protected DishEntity() {
	}

	Long getId() {
		return id;
	}

	String getName() {
		return name;
	}

	int getPriceCents() {
		return priceCents;
	}

	boolean isDrink() {
		return drink;
	}
}
