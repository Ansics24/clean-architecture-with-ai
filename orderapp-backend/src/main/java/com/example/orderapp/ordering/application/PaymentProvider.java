package com.example.orderapp.ordering.application;

import com.example.orderapp.ordering.domain.PaymentDeclinedException;

/** Outbound port to an external payment provider. */
public interface PaymentProvider {

	/**
	 * Charges the given amount for an order.
	 *
	 * @return the provider's reference for the successful payment
	 * @throws PaymentDeclinedException if the provider does not accept the payment
	 */
	String charge(long orderId, int amountCents);
}
