package com.example.orderapp.ordering.application;

import com.example.orderapp.ordering.domain.Order;
import com.example.orderapp.ordering.domain.OrderAlreadyPaidException;
import com.example.orderapp.ordering.domain.OrderItem;
import com.example.orderapp.ordering.domain.OrderNotFoundException;
import com.example.orderapp.ordering.domain.PaymentDeclinedException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PayBillUseCaseTest {

	private static final Instant NOW = Instant.parse("2026-01-01T13:00:00Z");

	private final List<Order> stored = new ArrayList<>();
	private final List<Integer> charges = new ArrayList<>();
	private boolean decline;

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

	private final PaymentProvider provider = (orderId, amountCents) -> {
		if (decline) {
			throw new PaymentDeclinedException("Card declined");
		}
		charges.add(amountCents);
		return "REF-" + orderId;
	};

	private final PayBillUseCase payBill = new PayBillUseCase(orders, provider,
			Clock.fixed(NOW, ZoneOffset.UTC));

	private void placed() {
		stored.add(new Order(7L, List.of(new OrderItem(1, "Soup", 650, 1), new OrderItem(2, "Beer", 450, 2)),
				Instant.parse("2026-01-01T12:00:00Z")));
	}

	@Test
	void chargesTheOrderTotalAndMarksTheOrderAsPaid() {
		placed();

		Order paid = payBill.pay(7);

		assertEquals(List.of(1550), charges);
		assertTrue(paid.isPaid());
		assertEquals("REF-7", paid.payment().reference());
		assertEquals(NOW, paid.payment().paidAt());
		assertTrue(orders.findById(7).orElseThrow().isPaid());
	}

	@Test
	void doesNotChargeTwice() {
		placed();
		payBill.pay(7);

		assertThrows(OrderAlreadyPaidException.class, () -> payBill.pay(7));
		assertEquals(1, charges.size());
	}

	@Test
	void declinedPaymentLeavesOrderUnpaid() {
		placed();
		decline = true;

		assertThrows(PaymentDeclinedException.class, () -> payBill.pay(7));
		assertFalse(orders.findById(7).orElseThrow().isPaid());
	}

	@Test
	void rejectsUnknownOrder() {
		assertThrows(OrderNotFoundException.class, () -> payBill.pay(99));
	}
}
