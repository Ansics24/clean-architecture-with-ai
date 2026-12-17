package com.example.orderapp.application;

/** The payment provider declined the payment, so the order stays unpaid. */
public class PaymentDeclinedException extends RuntimeException {

	public PaymentDeclinedException(String message) {
		super(message);
	}
}
