package com.example.orderapp.ordering.domain;

import java.time.Instant;

/** Proof that an order was paid. The reference is issued by the payment provider. */
public record Payment(String reference, Instant paidAt) {

	public Payment {
		if (reference == null || reference.isBlank()) {
			throw new IllegalArgumentException("A payment needs a provider reference");
		}
	}
}
