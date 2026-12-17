package com.example.orderapp.domain;

import java.util.List;
import java.util.Objects;

/**
 * An order placed by a guest. {@code paymentReference} is the reference the payment provider returned
 * for the payment of this order; it is {@code null} as long as the order is not paid.
 */
public record Order(Long id, List<OrderItem> items, boolean paid, String paymentReference) {

	public Order {
		if (items == null || items.isEmpty()) {
			throw new IllegalArgumentException("An order needs at least one dish");
		}
		items = List.copyOf(items);
	}

	/** An order that has not been paid yet. */
	public Order(Long id, List<OrderItem> items) {
		this(id, items, false, null);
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
		return new Order(id, updated, paid, paymentReference);
	}

	/** An order can be paid exactly once; the reference identifies the payment at the provider. */
	public Order markPaid(String reference) {
		if (paid) {
			throw new IllegalArgumentException("Order " + id + " has already been paid");
		}
		if (reference == null || reference.isBlank()) {
			throw new IllegalArgumentException("A payment needs a reference from the payment provider");
		}
		return new Order(id, items, true, reference);
	}
}
