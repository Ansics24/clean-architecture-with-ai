package com.example.orderapp.ordering.application;

import com.example.orderapp.ordering.domain.Order;

import java.util.List;

public class ListOpenOrdersUseCase {

	private final OrderRepository orders;

	public ListOpenOrdersUseCase(OrderRepository orders) {
		this.orders = orders;
	}

	public List<Order> listOpenOrders() {
		return orders.findOpen();
	}
}
