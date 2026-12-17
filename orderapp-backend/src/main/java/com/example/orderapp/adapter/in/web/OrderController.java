package com.example.orderapp.adapter.in.web;

import com.example.orderapp.application.OrderLine;
import com.example.orderapp.application.OrderService;
import com.example.orderapp.application.PaymentService;
import com.example.orderapp.domain.Order;
import com.example.orderapp.domain.OrderItem;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
	private final PaymentService paymentService;

	OrderController(OrderService orderService, PaymentService paymentService) {
		this.orderService = orderService;
		this.paymentService = paymentService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	OrderResponse placeOrder(@RequestBody PlaceOrderRequest request) {
		List<OrderLine> lines = request.items() == null ? List.of()
				: request.items().stream().map(item -> new OrderLine(item.dishId(), item.quantity())).toList();
		return toResponse(orderService.placeOrder(lines));
	}

	@GetMapping("/open")
	List<OrderResponse> listOpenOrders() {
		return orderService.listOpenOrders().stream().map(OrderController::toResponse).toList();
	}

	@PostMapping("/{orderId}/items/{itemId}/done")
	OrderResponse markItemDone(@PathVariable("orderId") Long orderId, @PathVariable("itemId") Long itemId) {
		return toResponse(orderService.markItemDone(orderId, itemId));
	}

	@PostMapping("/{orderId}/pay")
	OrderResponse payOrder(@PathVariable("orderId") Long orderId) {
		return toResponse(paymentService.payOrder(orderId));
	}

	private static OrderResponse toResponse(Order order) {
		List<OrderItemResponse> items = order.items().stream().map(OrderController::toResponse).toList();
		return new OrderResponse(order.id(), items, order.totalCents(), order.paid());
	}

	private static OrderItemResponse toResponse(OrderItem item) {
		return new OrderItemResponse(item.id(), item.dishId(), item.dishName(), item.unitPriceCents(), item.quantity(),
				item.lineTotalCents(), item.done());
	}

	record PlaceOrderRequest(List<OrderItemRequest> items) {
	}

	record OrderItemRequest(Long dishId, int quantity) {
	}

	record OrderResponse(Long id, List<OrderItemResponse> items, int totalCents, boolean paid) {
	}

	record OrderItemResponse(Long id, Long dishId, String dishName, int unitPriceCents, int quantity, int lineTotalCents,
			boolean done) {
	}
}
