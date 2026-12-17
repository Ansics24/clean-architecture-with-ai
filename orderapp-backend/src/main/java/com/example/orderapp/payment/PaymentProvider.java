package com.example.orderapp.payment;

/**
 * An external payment provider that collects money for a bill.
 * The application only depends on this interface, so the provider can be replaced without touching the order logic.
 */
public interface PaymentProvider {

	/**
	 * Charges the given amount.
	 *
	 * @param amountCents the amount to charge, in cents
	 * @param description a short text describing the charge, for example the order number
	 * @return the reference the provider assigned to the payment
	 * @throws PaymentFailedException if the provider does not accept the payment
	 */
	String charge(long amountCents, String description);

}
