package com.example.orderapp.payment;

import java.util.UUID;

import org.springframework.stereotype.Component;

/**
 * Stand-in for a real payment provider. Every payment is accepted and gets a generated reference.
 */
@Component
public class SimulatedPaymentProvider implements PaymentProvider {

	@Override
	public String charge(long amountCents, String description) {
		if (amountCents < 0) {
			throw new PaymentFailedException("The amount must not be negative.");
		}
		return "SIM-" + UUID.randomUUID();
	}

}
