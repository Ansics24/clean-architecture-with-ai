package com.example.orderapp.ordering.adapter.out.persistence;

import com.example.orderapp.ordering.application.OrderRepository;
import com.example.orderapp.ordering.domain.Order;
import com.example.orderapp.ordering.domain.OrderItem;
import org.springframework.stereotype.Repository;

@Repository
class JpaOrderRepository implements OrderRepository {

	private final OrderJpaRepository jpa;

	JpaOrderRepository(OrderJpaRepository jpa) {
		this.jpa = jpa;
	}

	@Override
	public Order save(Order order) {
		OrderEntity entity = new OrderEntity();
		entity.placedAt = order.placedAt();
		for (OrderItem item : order.items()) {
			OrderItemEntity ie = new OrderItemEntity();
			ie.dishId = item.dishId();
			ie.dishName = item.dishName();
			ie.unitPriceCents = item.unitPriceCents();
			ie.quantity = item.quantity();
			entity.items.add(ie);
		}
		OrderEntity saved = jpa.save(entity);
		return new Order(saved.id, order.items(), saved.placedAt);
	}
}
