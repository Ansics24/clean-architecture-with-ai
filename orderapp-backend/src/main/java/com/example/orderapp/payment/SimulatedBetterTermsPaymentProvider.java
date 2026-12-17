package com.example.orderapp.payment;

import java.util.UUID;

import org.springframework.stereotype.Component;

/**
 * Simulated payment provider that replaces the previous one. It is assumed to grant better conditions
 * (for example lower fees), so the restaurant keeps more of each payment. Like the previous stand-in,
 * every payment is accepted and gets a generated reference, which is prefixed with "BT-" to show the provider.
 */
@Component
public class SimulatedBetterTermsPaymentProvider implements PaymentProvider {

	@Override
	public String charge(long amountCents, String description) {
		if (amountCents < 0) {
			throw new PaymentFailedException("The amount must not be negative.");
		}
		return "BT-" + UUID.randomUUID();
	}

}
