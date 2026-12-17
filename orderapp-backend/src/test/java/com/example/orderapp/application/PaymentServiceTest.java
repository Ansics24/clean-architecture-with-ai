package com.example.orderapp.application;

import com.example.orderapp.application.port.out.OrderRepository;
import com.example.orderapp.application.port.out.PaymentProvider;
import com.example.orderapp.domain.Order;
import com.example.orderapp.domain.OrderItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentServiceTest {

	private InMemoryOrders orders;
	private RecordingProvider provider;
	private PaymentService paymentService;

	@BeforeEach
	void setUp() {
		orders = new InMemoryOrders();
		provider = new RecordingProvider();
		paymentService = new PaymentService(orders, provider);
		orders.save(new Order(1L, List.of(
				new OrderItem(10L, 1L, "Margherita Pizza", 1290, 2, false),
				new OrderItem(11L, 5L, "Cola", 350, 1, false))));
	}

	@Test
	void payingChargesTheOrderTotalAndMarksItPaid() {
		Order paid = paymentService.payOrder(1L);

		assertThat(provider.chargedOrderId).isEqualTo(1L);
		assertThat(provider.chargedAmountCents).isEqualTo(1290 * 2 + 350);
		assertThat(paid.paid()).isTrue();
		assertThat(paid.paymentReference()).isEqualTo("REF-1");
		assertThat(orders.findById(1L).orElseThrow().paid()).isTrue();
	}

	@Test
	void payingAnAlreadyPaidOrderDoesNotChargeAgain() {
		paymentService.payOrder(1L);
		provider.charges = 0;

		assertThatThrownBy(() -> paymentService.payOrder(1L))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("already been paid");
		assertThat(provider.charges).isZero();
	}

	@Test
	void declinedPaymentLeavesTheOrderUnpaid() {
		provider.decline = true;

		assertThatThrownBy(() -> paymentService.payOrder(1L))
				.isInstanceOf(PaymentDeclinedException.class);
		assertThat(orders.findById(1L).orElseThrow().paid()).isFalse();
	}

	@Test
	void unknownOrderIsRejectedWithoutCharging() {
		assertThatThrownBy(() -> paymentService.payOrder(99L))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("99");
		assertThat(provider.charges).isZero();
	}

	/** Fake provider: records the charge and returns a predictable reference, or declines on request. */
	private static class RecordingProvider implements PaymentProvider {

		boolean decline;
		int charges;
		Long chargedOrderId;
		int chargedAmountCents;

		@Override
		public String charge(Long orderId, int amountCents) {
			if (decline) {
				throw new PaymentDeclinedException("Card declined");
			}
			charges++;
			chargedOrderId = orderId;
			chargedAmountCents = amountCents;
			return "REF-" + charges;
		}
	}

	/** Fake repository keeping orders in a map. */
	private static class InMemoryOrders implements OrderRepository {

		private final Map<Long, Order> stored = new HashMap<>();

		@Override
		public Order save(Order order) {
			stored.put(order.id(), order);
			return order;
		}

		@Override
		public List<Order> findAll() {
			return new ArrayList<>(stored.values());
		}

		@Override
		public Optional<Order> findById(Long id) {
			return Optional.ofNullable(stored.get(id));
		}
	}
}
