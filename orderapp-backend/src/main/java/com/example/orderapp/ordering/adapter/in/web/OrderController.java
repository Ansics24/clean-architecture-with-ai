package com.example.orderapp.ordering.adapter.in.web;

import com.example.orderapp.ordering.application.PlaceOrderUseCase;
import com.example.orderapp.ordering.domain.InvalidOrderException;
import com.example.orderapp.ordering.domain.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
class OrderController {

	record LineRequest(long dishId, int quantity) {
	}

	record PlaceOrderRequest(List<LineRequest> items) {
	}

	record ItemResponse(long dishId, String dishName, int unitPriceCents, int quantity) {
	}

	record OrderResponse(long id, List<ItemResponse> items, int totalCents, Instant placedAt) {
	}

	private final PlaceOrderUseCase placeOrder;

	OrderController(PlaceOrderUseCase placeOrder) {
		this.placeOrder = placeOrder;
	}

	@PostMapping
	ResponseEntity<OrderResponse> place(@RequestBody PlaceOrderRequest request) {
		List<PlaceOrderUseCase.Line> lines = request.items() == null ? null
				: request.items().stream().map(l -> new PlaceOrderUseCase.Line(l.dishId(), l.quantity())).toList();
		Order order = placeOrder.placeOrder(lines);
		OrderResponse body = new OrderResponse(order.id(),
				order.items().stream()
						.map(i -> new ItemResponse(i.dishId(), i.dishName(), i.unitPriceCents(), i.quantity()))
						.toList(),
				order.totalCents(), order.placedAt());
		return ResponseEntity.status(HttpStatus.CREATED).body(body);
	}

	@ExceptionHandler(InvalidOrderException.class)
	ResponseEntity<Map<String, String>> invalid(InvalidOrderException e) {
		return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
	}
}
