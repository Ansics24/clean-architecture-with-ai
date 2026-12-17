package com.example.orderapp.ordering.domain;

public class OrderAlreadyPaidException extends RuntimeException {

	public OrderAlreadyPaidException(String message) {
		super(message);
	}
}
