package com.example.orderapp.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

	private static Order placedOrder() {
		return new Order(1L, List.of(
				new OrderItem(10L, 1L, "Margherita Pizza", 1290, 2, false),
				new OrderItem(11L, 5L, "Cola", 350, 1, false)));
	}

	@Test
	void orderIsOpenWhileAnyItemIsNotDone() {
		Order order = placedOrder();

		assertThat(order.isOpen()).isTrue();
		assertThat(order.markItemDone(10L).isOpen()).isTrue();
	}

	@Test
	void orderIsClosedOnceAllItemsAreDone() {
		Order order = placedOrder().markItemDone(10L).markItemDone(11L);

		assertThat(order.isOpen()).isFalse();
		assertThat(order.items()).extracting(OrderItem::done).containsOnly(true);
	}

	@Test
	void markingAnItemDoneLeavesOtherItemsAndTotalUnchanged() {
		Order order = placedOrder().markItemDone(11L);

		assertThat(order.items().get(0).done()).isFalse();
		assertThat(order.items().get(1).done()).isTrue();
		assertThat(order.totalCents()).isEqualTo(1290 * 2 + 350);
	}

	@Test
	void markingAnItemDoneTwiceIsAllowed() {
		Order order = placedOrder().markItemDone(10L).markItemDone(10L);

		assertThat(order.items().get(0).done()).isTrue();
	}

	@Test
	void unknownItemIsRejected() {
		assertThatThrownBy(() -> placedOrder().markItemDone(99L))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("99");
	}

	@Test
	void newOrderIsUnpaid() {
		assertThat(placedOrder().paid()).isFalse();
		assertThat(placedOrder().paymentReference()).isNull();
	}

	@Test
	void markingPaidStoresTheProviderReference() {
		Order order = placedOrder().markPaid("SIM-1");

		assertThat(order.paid()).isTrue();
		assertThat(order.paymentReference()).isEqualTo("SIM-1");
	}

	@Test
	void payingAnOrderTwiceIsRejected() {
		Order paid = placedOrder().markPaid("SIM-1");

		assertThatThrownBy(() -> paid.markPaid("SIM-2"))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("already been paid");
	}

	@Test
	void paymentNeedsAProviderReference() {
		assertThatThrownBy(() -> placedOrder().markPaid(" "))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void markingAnItemDoneKeepsThePaymentState() {
		Order order = placedOrder().markPaid("SIM-1").markItemDone(10L);

		assertThat(order.paid()).isTrue();
		assertThat(order.paymentReference()).isEqualTo("SIM-1");
	}
}
