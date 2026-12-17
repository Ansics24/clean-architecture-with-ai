package com.example.orderapp.ordering.adapter.in.web;

import com.example.orderapp.ordering.application.PayBillUseCase;
import com.example.orderapp.ordering.domain.Order;
import com.example.orderapp.ordering.domain.OrderAlreadyPaidException;
import com.example.orderapp.ordering.domain.OrderNotFoundException;
import com.example.orderapp.ordering.domain.PaymentDeclinedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/orders/{orderId}/payment")
class PaymentController {

	record PaymentResponse(long orderId, int amountCents, String reference, Instant paidAt) {
	}

	private final PayBillUseCase payBill;

	PaymentController(PayBillUseCase payBill) {
		this.payBill = payBill;
	}

	@PostMapping
	PaymentResponse pay(@PathVariable long orderId) {
		Order order = payBill.pay(orderId);
		return new PaymentResponse(order.id(), order.totalCents(), order.payment().reference(),
				order.payment().paidAt());
	}

	@ExceptionHandler(OrderNotFoundException.class)
	ResponseEntity<Map<String, String>> notFound(OrderNotFoundException e) {
		return error(HttpStatus.NOT_FOUND, e);
	}

	@ExceptionHandler(OrderAlreadyPaidException.class)
	ResponseEntity<Map<String, String>> alreadyPaid(OrderAlreadyPaidException e) {
		return error(HttpStatus.CONFLICT, e);
	}

	@ExceptionHandler(PaymentDeclinedException.class)
	ResponseEntity<Map<String, String>> declined(PaymentDeclinedException e) {
		return error(HttpStatus.PAYMENT_REQUIRED, e);
	}

	private static ResponseEntity<Map<String, String>> error(HttpStatus status, RuntimeException e) {
		return ResponseEntity.status(status).body(Map.of("message", e.getMessage()));
	}
}
