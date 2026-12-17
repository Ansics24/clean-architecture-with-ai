package com.example.orderapp.ordering.application;

import com.example.orderapp.ordering.domain.Dish;
import com.example.orderapp.ordering.domain.InvalidOrderException;
import com.example.orderapp.ordering.domain.Order;
import com.example.orderapp.ordering.domain.OrderItem;

import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PlaceOrderUseCase {

	public record Line(long dishId, int quantity) {
	}

	private final DishRepository dishes;
	private final OrderRepository orders;
	private final Clock clock;

	public PlaceOrderUseCase(DishRepository dishes, OrderRepository orders, Clock clock) {
		this.dishes = dishes;
		this.orders = orders;
		this.clock = clock;
	}

	public Order placeOrder(List<Line> lines) {
		if (lines == null || lines.isEmpty()) {
			throw new InvalidOrderException("An order needs at least one item");
		}
		// Merge duplicate dishes; prices always come from the server, never from the client.
		Map<Long, Integer> quantities = new LinkedHashMap<>();
		for (Line line : lines) {
			if (line.quantity() < 1) {
				throw new InvalidOrderException("Quantity must be at least 1");
			}
			quantities.merge(line.dishId(), line.quantity(), Integer::sum);
		}
		Map<Long, Dish> found = dishes.findAllById(quantities.keySet()).stream()
				.collect(Collectors.toMap(Dish::id, d -> d));
		List<OrderItem> items = quantities.entrySet().stream().map(e -> {
			Dish dish = found.get(e.getKey());
			if (dish == null) {
				throw new InvalidOrderException("Unknown dish: " + e.getKey());
			}
			return new OrderItem(dish.id(), dish.name(), dish.priceCents(), e.getValue());
		}).toList();
		return orders.save(new Order(null, items, Instant.now(clock)));
	}
}
