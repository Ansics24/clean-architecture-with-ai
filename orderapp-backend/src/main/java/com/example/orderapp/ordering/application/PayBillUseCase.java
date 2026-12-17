package com.example.orderapp.ordering.application;

import com.example.orderapp.ordering.domain.Order;
import com.example.orderapp.ordering.domain.OrderAlreadyPaidException;
import com.example.orderapp.ordering.domain.OrderNotFoundException;
import com.example.orderapp.ordering.domain.Payment;

import java.time.Clock;
import java.time.Instant;

public class PayBillUseCase {

	private final OrderRepository orders;
	private final PaymentProvider paymentProvider;
	private final Clock clock;

	public PayBillUseCase(OrderRepository orders, PaymentProvider paymentProvider, Clock clock) {
		this.orders = orders;
		this.paymentProvider = paymentProvider;
		this.clock = clock;
	}

	public Order pay(long orderId) {
		Order order = orders.findById(orderId)
				.orElseThrow(() -> new OrderNotFoundException("Unknown order: " + orderId));
		// Check before charging so a guest is never charged twice for the same bill.
		if (order.isPaid()) {
			throw new OrderAlreadyPaidException("Order " + orderId + " is already paid");
		}
		String reference = paymentProvider.charge(orderId, order.totalCents());
		return orders.save(order.pay(new Payment(reference, Instant.now(clock))));
	}
}
