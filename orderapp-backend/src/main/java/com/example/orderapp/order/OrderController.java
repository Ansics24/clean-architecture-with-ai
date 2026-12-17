package com.example.orderapp.order;

import java.time.Instant;
import java.util.List;

import com.example.orderapp.order.OrderService.OrderLine;
import com.example.orderapp.payment.PaymentFailedException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService orderService;

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public OrderResponse placeOrder(@RequestBody PlaceOrderRequest request) {
		List<OrderLine> lines = request.items() == null ? List.of() : request.items().stream()
				.map(i -> new OrderLine(i.dishId(), i.quantity()))
				.toList();
		return OrderResponse.from(orderService.placeOrder(lines));
	}

	/** Pays the bill of an order through the payment provider. */
	@PostMapping("/{orderId}/payment")
	public OrderResponse payOrder(@PathVariable long orderId) {
		return OrderResponse.from(orderService.payOrder(orderId));
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResponse> invalidOrder(IllegalArgumentException e) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(e.getMessage()));
	}

	@ExceptionHandler(IllegalStateException.class)
	public ResponseEntity<ErrorResponse> alreadyPaid(IllegalStateException e) {
		return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(e.getMessage()));
	}

	@ExceptionHandler(PaymentFailedException.class)
	public ResponseEntity<ErrorResponse> paymentFailed(PaymentFailedException e) {
		return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(new ErrorResponse(e.getMessage()));
	}

	public record PlaceOrderRequest(List<Item> items) {
		public record Item(long dishId, int quantity) {
		}
	}

	public record OrderResponse(Long id, Instant placedAt, List<ItemResponse> items, int totalCents, boolean paid) {

		static OrderResponse from(Order order) {
			List<ItemResponse> items = order.getItems().stream()
					.map(i -> new ItemResponse(i.getDish().getId(), i.getDishName(), i.getQuantity(),
							i.getUnitPriceCents(), i.lineTotalCents()))
					.toList();
			return new OrderResponse(order.getId(), order.getPlacedAt(), items, order.totalCents(), order.isPaid());
		}
	}

	public record ItemResponse(Long dishId, String name, int quantity, int unitPriceCents, int lineTotalCents) {
	}

	public record ErrorResponse(String message) {
	}
}
