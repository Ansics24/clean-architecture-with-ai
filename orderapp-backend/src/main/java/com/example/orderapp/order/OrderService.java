package com.example.orderapp.order;

import java.time.Clock;
import java.util.List;

import com.example.orderapp.menu.Dish;
import com.example.orderapp.menu.DishRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

	private final OrderRepository orders;
	private final DishRepository dishes;
	private final Clock clock;

	public OrderService(OrderRepository orders, DishRepository dishes, Clock clock) {
		this.orders = orders;
		this.dishes = dishes;
		this.clock = clock;
	}

	/**
	 * Stores a new order with the given lines.
	 *
	 * @throws IllegalArgumentException if there are no lines, a quantity is below 1, or a dish does not exist
	 */
	@Transactional
	public Order placeOrder(List<OrderLine> lines) {
		if (lines == null || lines.isEmpty()) {
			throw new IllegalArgumentException("An order needs at least one dish.");
		}
		Order order = new Order(clock.instant());
		for (OrderLine line : lines) {
			if (line.quantity() < 1) {
				throw new IllegalArgumentException("Quantity must be at least 1.");
			}
			Dish dish = dishes.findById(line.dishId())
					.orElseThrow(() -> new IllegalArgumentException("Unknown dish: " + line.dishId()));
			order.addItem(new OrderItem(order, dish, line.quantity()));
		}
		return orders.save(order);
	}

	public record OrderLine(long dishId, int quantity) {
	}

}
