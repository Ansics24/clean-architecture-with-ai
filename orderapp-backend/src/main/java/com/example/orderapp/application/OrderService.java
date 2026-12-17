package com.example.orderapp.application;

import com.example.orderapp.application.port.out.DishRepository;
import com.example.orderapp.application.port.out.OrderRepository;
import com.example.orderapp.domain.Dish;
import com.example.orderapp.domain.Order;
import com.example.orderapp.domain.OrderItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

	private final DishRepository dishRepository;
	private final OrderRepository orderRepository;
	private final boolean happyHour;

	public OrderService(DishRepository dishRepository, OrderRepository orderRepository,
			@Value("${orderapp.happy-hour.enabled:false}") boolean happyHour) {
		this.dishRepository = dishRepository;
		this.orderRepository = orderRepository;
		this.happyHour = happyHour;
	}

	/**
	 * Places an order for the given lines. The unit price is copied from the dish catalog
	 * at this moment, so later price changes do not alter placed orders. During happy hour
	 * drinks are priced with their happy hour discount.
	 */
	@Transactional
	public Order placeOrder(List<OrderLine> lines) {
		if (lines == null || lines.isEmpty()) {
			throw new IllegalArgumentException("An order needs at least one dish");
		}
		List<OrderItem> items = lines.stream().map(this::toOrderItem).toList();
		return orderRepository.save(new Order(null, items));
	}

	/** Orders the kitchen still has to work on, oldest first. */
	@Transactional(readOnly = true)
	public List<Order> listOpenOrders() {
		return orderRepository.findAll().stream().filter(Order::isOpen).toList();
	}

	@Transactional
	public Order markItemDone(Long orderId, Long itemId) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new IllegalArgumentException("Unknown order: " + orderId));
		return orderRepository.save(order.markItemDone(itemId));
	}

	private OrderItem toOrderItem(OrderLine line) {
		Dish dish = dishRepository.findById(line.dishId())
				.orElseThrow(() -> new IllegalArgumentException("Unknown dish: " + line.dishId()));
		return new OrderItem(dish.id(), dish.name(), dish.unitPriceCents(happyHour), line.quantity());
	}
}
