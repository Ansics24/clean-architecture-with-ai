package com.example.orderapp.adapter.in.web;

import com.example.orderapp.application.OrderLine;
import com.example.orderapp.application.OrderService;
import com.example.orderapp.domain.Order;
import com.example.orderapp.domain.OrderItem;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
class OrderController {

	private final OrderService orderService;

	OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	OrderResponse placeOrder(@RequestBody PlaceOrderRequest request) {
		List<OrderLine> lines = request.items() == null ? List.of()
				: request.items().stream().map(item -> new OrderLine(item.dishId(), item.quantity())).toList();
		return toResponse(orderService.placeOrder(lines));
	}

	private static OrderResponse toResponse(Order order) {
		List<OrderItemResponse> items = order.items().stream().map(OrderController::toResponse).toList();
		return new OrderResponse(order.id(), items, order.totalCents());
	}

	private static OrderItemResponse toResponse(OrderItem item) {
		return new OrderItemResponse(item.dishId(), item.dishName(), item.unitPriceCents(), item.quantity(),
				item.lineTotalCents());
	}

	record PlaceOrderRequest(List<OrderItemRequest> items) {
	}

	record OrderItemRequest(Long dishId, int quantity) {
	}

	record OrderResponse(Long id, List<OrderItemResponse> items, int totalCents) {
	}

	record OrderItemResponse(Long dishId, String dishName, int unitPriceCents, int quantity, int lineTotalCents) {
	}
}
