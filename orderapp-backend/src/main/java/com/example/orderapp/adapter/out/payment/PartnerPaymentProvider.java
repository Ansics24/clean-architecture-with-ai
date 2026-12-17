package com.example.orderapp.adapter.out.payment;

import com.example.orderapp.application.port.out.PaymentProvider;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Simulated payment provider that is assumed to grant better conditions than the previous one
 * (for example lower fees). The simulation does not model fees: every payment is approved and gets a
 * generated reference with the {@code PARTNER-} prefix, so payments through this provider can be
 * told apart from earlier ones.
 */
@Component
class PartnerPaymentProvider implements PaymentProvider {

	@Override
	public String charge(Long orderId, int amountCents) {
		return "PARTNER-" + UUID.randomUUID();
	}
}
