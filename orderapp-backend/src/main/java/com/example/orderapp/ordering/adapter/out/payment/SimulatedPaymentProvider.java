package com.example.orderapp.ordering.adapter.out.payment;

import com.example.orderapp.ordering.application.PaymentProvider;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Stand-in for a real payment provider: accepts every payment. */
@Component
class SimulatedPaymentProvider implements PaymentProvider {

	@Override
	public String charge(long orderId, int amountCents) {
		return "SIM-" + UUID.randomUUID();
	}
}
