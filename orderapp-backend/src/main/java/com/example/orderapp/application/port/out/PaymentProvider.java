package com.example.orderapp.application.port.out;

/** Outgoing port to a payment provider. Implementations live in the adapters. */
public interface PaymentProvider {

	/**
	 * Charges the given amount for an order and returns the provider's reference for the payment.
	 *
	 * @throws com.example.orderapp.application.PaymentDeclinedException if the provider declines the payment
	 */
	String charge(Long orderId, int amountCents);
}
