package com.example.orderapp.domain;

public record OrderItem(Long id, Long dishId, String dishName, int unitPriceCents, int quantity, boolean done) {

	public OrderItem {
		if (quantity < 1) {
			throw new IllegalArgumentException("Quantity must be at least 1 for dish " + dishName);
		}
	}

	/** An item that has not been placed yet: no id, not done. */
	public OrderItem(Long dishId, String dishName, int unitPriceCents, int quantity) {
		this(null, dishId, dishName, unitPriceCents, quantity, false);
	}

	public OrderItem markDone() {
		return new OrderItem(id, dishId, dishName, unitPriceCents, quantity, true);
	}

	public int lineTotalCents() {
		return unitPriceCents * quantity;
	}
}
