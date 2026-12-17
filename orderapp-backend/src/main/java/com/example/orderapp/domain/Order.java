package com.example.orderapp.domain;

import java.util.List;

public record Order(Long id, List<OrderItem> items) {

	public Order {
		if (items == null || items.isEmpty()) {
			throw new IllegalArgumentException("An order needs at least one dish");
		}
		items = List.copyOf(items);
	}

	public int totalCents() {
		return items.stream().mapToInt(OrderItem::lineTotalCents).sum();
	}
}
