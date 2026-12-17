package com.example.orderapp.ordering.domain;

import java.time.Instant;
import java.util.List;

public record Order(Long id, List<OrderItem> items, Instant placedAt) {

	public Order {
		if (items == null || items.isEmpty()) {
			throw new InvalidOrderException("An order needs at least one item");
		}
		items = List.copyOf(items);
	}

	public int totalCents() {
		return items.stream().mapToInt(OrderItem::totalCents).sum();
	}
}
