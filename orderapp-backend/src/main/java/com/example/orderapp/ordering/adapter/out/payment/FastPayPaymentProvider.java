package com.example.orderapp.ordering.adapter.out.payment;

import com.example.orderapp.ordering.application.PaymentProvider;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Simulated "FastPay" provider, replacing the previous simulated provider. It is assumed to grant
 * better conditions (lower fees, faster payout) than its predecessor; the conditions are not
 * modelled in the {@link PaymentProvider} port, so the simulation simply accepts every payment.
 */
@Component
class FastPayPaymentProvider implements PaymentProvider {

	@Override
	public String charge(long orderId, int amountCents) {
		return "FASTPAY-" + UUID.randomUUID();
	}
}
