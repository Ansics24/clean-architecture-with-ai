package com.example.orderapp.ordering.domain;

public class PaymentDeclinedException extends RuntimeException {

	public PaymentDeclinedException(String message) {
		super(message);
	}
}
