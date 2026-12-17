package com.example.orderapp.ordering.domain;

import java.time.Instant;
import java.util.List;

public record Order(Long id, List<OrderItem> items, Instant placedAt, Payment payment) {

	/** An order that has not been paid yet. */
	public Order(Long id, List<OrderItem> items, Instant placedAt) {
		this(id, items, placedAt, null);
	}

	public Order {
		if (items == null || items.isEmpty()) {
			throw new InvalidOrderException("An order needs at least one item");
		}
		items = List.copyOf(items);
	}

	public int totalCents() {
		return items.stream().mapToInt(OrderItem::totalCents).sum();
	}

	/** An order stays open until the kitchen has finished every item. */
	public boolean isOpen() {
		return items.stream().anyMatch(i -> !i.done());
	}

	/** Returns a copy of this order in which the item for the given dish is marked as done. */
	public Order markItemDone(long dishId) {
		if (items.stream().noneMatch(i -> i.dishId() == dishId)) {
			throw new OrderNotFoundException("Order " + id + " has no item for dish " + dishId);
		}
		return new Order(id, items.stream().map(i -> i.dishId() == dishId ? i.markDone() : i).toList(), placedAt,
				payment);
	}

	public boolean isPaid() {
		return payment != null;
	}

	/** Returns a copy of this order that is settled by the given payment. */
	public Order pay(Payment payment) {
		if (isPaid()) {
			throw new OrderAlreadyPaidException("Order " + id + " is already paid");
		}
		return new Order(id, items, placedAt, payment);
	}
}
