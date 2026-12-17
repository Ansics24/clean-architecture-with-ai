package com.example.orderapp.ordering.application;

import com.example.orderapp.ordering.domain.Order;
import com.example.orderapp.ordering.domain.OrderNotFoundException;

public class MarkItemDoneUseCase {

	private final OrderRepository orders;

	public MarkItemDoneUseCase(OrderRepository orders) {
		this.orders = orders;
	}

	public Order markItemDone(long orderId, long dishId) {
		Order order = orders.findById(orderId)
				.orElseThrow(() -> new OrderNotFoundException("Unknown order: " + orderId));
		return orders.save(order.markItemDone(dishId));
	}
}
