package com.example.orderapp.domain;

import java.util.List;
import java.util.Objects;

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

	/** An order is open for the kitchen as long as one of its items is not done. */
	public boolean isOpen() {
		return items.stream().anyMatch(item -> !item.done());
	}

	public Order markItemDone(Long itemId) {
		if (items.stream().noneMatch(item -> Objects.equals(item.id(), itemId))) {
			throw new IllegalArgumentException("Unknown item: " + itemId);
		}
		List<OrderItem> updated = items.stream()
				.map(item -> Objects.equals(item.id(), itemId) ? item.markDone() : item)
				.toList();
		return new Order(id, updated);
	}
}
