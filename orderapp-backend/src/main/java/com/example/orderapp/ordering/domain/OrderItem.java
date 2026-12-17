package com.example.orderapp.ordering.domain;

/** A line of an order. Name and price are a snapshot of the dish at the time of ordering. */
public record OrderItem(long dishId, String dishName, int unitPriceCents, int quantity) {

	public OrderItem {
		if (quantity < 1) {
			throw new InvalidOrderException("Quantity must be at least 1");
		}
	}

	public int totalCents() {
		return unitPriceCents * quantity;
	}
}
