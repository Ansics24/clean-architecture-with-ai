package com.example.orderapp.domain;

public record OrderItem(Long dishId, String dishName, int unitPriceCents, int quantity) {

	public OrderItem {
		if (quantity < 1) {
			throw new IllegalArgumentException("Quantity must be at least 1 for dish " + dishName);
		}
	}

	public int lineTotalCents() {
		return unitPriceCents * quantity;
	}
}
