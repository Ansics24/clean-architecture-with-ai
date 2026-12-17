package com.example.orderapp.ordering.adapter.in.web;

import com.example.orderapp.ordering.application.ListOpenOrdersUseCase;
import com.example.orderapp.ordering.application.MarkItemDoneUseCase;
import com.example.orderapp.ordering.domain.Order;
import com.example.orderapp.ordering.domain.OrderNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/kitchen/orders")
class KitchenController {

	record ItemResponse(long dishId, String dishName, int quantity, boolean done) {
	}

	record OrderResponse(long id, List<ItemResponse> items, Instant placedAt, boolean open) {
	}

	private final ListOpenOrdersUseCase listOpenOrders;
	private final MarkItemDoneUseCase markItemDone;

	KitchenController(ListOpenOrdersUseCase listOpenOrders, MarkItemDoneUseCase markItemDone) {
		this.listOpenOrders = listOpenOrders;
		this.markItemDone = markItemDone;
	}

	@GetMapping
	List<OrderResponse> openOrders() {
		return listOpenOrders.listOpenOrders().stream().map(KitchenController::toResponse).toList();
	}

	@PostMapping("/{orderId}/items/{dishId}/done")
	OrderResponse markDone(@PathVariable long orderId, @PathVariable long dishId) {
		return toResponse(markItemDone.markItemDone(orderId, dishId));
	}

	@ExceptionHandler(OrderNotFoundException.class)
	ResponseEntity<Map<String, String>> notFound(OrderNotFoundException e) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
	}

	private static OrderResponse toResponse(Order o) {
		return new OrderResponse(o.id(),
				o.items().stream().map(i -> new ItemResponse(i.dishId(), i.dishName(), i.quantity(), i.done()))
						.toList(),
				o.placedAt(), o.isOpen());
	}
}
