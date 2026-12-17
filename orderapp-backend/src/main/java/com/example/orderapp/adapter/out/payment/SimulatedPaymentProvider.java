package com.example.orderapp.adapter.out.payment;

import com.example.orderapp.application.port.out.PaymentProvider;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Stand-in for a real payment provider: every payment is approved and gets a generated reference. */
@Component
class SimulatedPaymentProvider implements PaymentProvider {

	@Override
	public String charge(Long orderId, int amountCents) {
		return "SIM-" + UUID.randomUUID();
	}
}
