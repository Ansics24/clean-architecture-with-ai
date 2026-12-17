package com.example.orderapp.order;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/kitchen")
public class KitchenController {

	private final OrderService orderService;

	public KitchenController(OrderService orderService) {
		this.orderService = orderService;
	}

	@GetMapping("/orders")
	public List<KitchenOrderResponse> openOrders() {
		return orderService.findOpenOrders().stream().map(KitchenOrderResponse::from).toList();
	}

	@PutMapping("/items/{itemId}/done")
	public ResponseEntity<Void> setItemDone(@PathVariable long itemId, @RequestBody SetDoneRequest request) {
		orderService.setItemDone(itemId, request.done());
		return ResponseEntity.noContent().build();
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<OrderController.ErrorResponse> unknownItem(IllegalArgumentException e) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new OrderController.ErrorResponse(e.getMessage()));
	}

	public record SetDoneRequest(boolean done) {
	}

	public record KitchenOrderResponse(Long id, Instant placedAt, List<KitchenItemResponse> items) {

		static KitchenOrderResponse from(Order order) {
			List<KitchenItemResponse> items = order.getItems().stream()
					.map(KitchenItemResponse::from)
					.toList();
			return new KitchenOrderResponse(order.getId(), order.getPlacedAt(), items);
		}
	}

	public record KitchenItemResponse(Long id, String name, int quantity, boolean done) {

		static KitchenItemResponse from(OrderItem item) {
			return new KitchenItemResponse(item.getId(), item.getDishName(), item.getQuantity(), item.isDone());
		}
	}
}
