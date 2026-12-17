package com.example.orderapp.ordering.application;

import com.example.orderapp.ordering.domain.Order;
import com.example.orderapp.ordering.domain.OrderItem;
import com.example.orderapp.ordering.domain.OrderNotFoundException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarkItemDoneUseCaseTest {

	private final List<Order> stored = new ArrayList<>();

	private final OrderRepository orders = new OrderRepository() {
		public Order save(Order o) {
			stored.removeIf(s -> s.id().equals(o.id()));
			stored.add(o);
			return o;
		}

		public Optional<Order> findById(long id) {
			return stored.stream().filter(o -> o.id() == id).findFirst();
		}

		public List<Order> findOpen() {
			return stored.stream().filter(Order::isOpen).toList();
		}
	};

	private final MarkItemDoneUseCase markDone = new MarkItemDoneUseCase(orders);

	private Order placed() {
		Order o = new Order(7L, List.of(new OrderItem(1, "Soup", 650, 1), new OrderItem(2, "Beer", 450, 2)),
				Instant.parse("2026-01-01T12:00:00Z"));
		stored.add(o);
		return o;
	}

	@Test
	void orderStaysOpenUntilAllItemsAreDone() {
		placed();

		Order after = markDone.markItemDone(7, 1);
		assertTrue(after.items().get(0).done());
		assertFalse(after.items().get(1).done());
		assertEquals(1, new ListOpenOrdersUseCase(orders).listOpenOrders().size());

		markDone.markItemDone(7, 2);
		assertTrue(new ListOpenOrdersUseCase(orders).listOpenOrders().isEmpty());
	}

	@Test
	void rejectsUnknownOrderOrItem() {
		placed();
		assertThrows(OrderNotFoundException.class, () -> markDone.markItemDone(99, 1));
		assertThrows(OrderNotFoundException.class, () -> markDone.markItemDone(7, 99));
	}
}
