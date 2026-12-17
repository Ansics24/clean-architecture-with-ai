package com.example.orderapp.payment;

/**
 * Thrown when the payment provider does not accept a payment.
 */
public class PaymentFailedException extends RuntimeException {

	public PaymentFailedException(String message) {
		super(message);
	}

}
