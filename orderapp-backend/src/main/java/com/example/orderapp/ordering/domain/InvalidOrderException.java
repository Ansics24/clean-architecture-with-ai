package com.example.orderapp.ordering.domain;

public class InvalidOrderException extends RuntimeException {

	public InvalidOrderException(String message) {
		super(message);
	}
}
