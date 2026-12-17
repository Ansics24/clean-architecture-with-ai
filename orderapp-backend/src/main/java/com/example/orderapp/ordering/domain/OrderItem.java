package com.example.orderapp.ordering.domain;

/**
 * A line of an order. Name and price are a snapshot of the dish at the time of ordering.
 * {@code done} is set by the kitchen once the item has been prepared.
 */
public record OrderItem(long dishId, String dishName, int unitPriceCents, int quantity, boolean done) {

	public OrderItem {
		if (quantity < 1) {
			throw new InvalidOrderException("Quantity must be at least 1");
		}
	}

	public OrderItem(long dishId, String dishName, int unitPriceCents, int quantity) {
		this(dishId, dishName, unitPriceCents, quantity, false);
	}

	public int totalCents() {
		return unitPriceCents * quantity;
	}

	public OrderItem markDone() {
		return new OrderItem(dishId, dishName, unitPriceCents, quantity, true);
	}
}
