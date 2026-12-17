package com.example.orderapp.adapter.out.persistence;

import com.example.orderapp.application.port.out.OrderRepository;
import com.example.orderapp.domain.Order;
import com.example.orderapp.domain.OrderItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
class OrderPersistenceAdapter implements OrderRepository {

	private final OrderJpaRepository jpaRepository;

	OrderPersistenceAdapter(OrderJpaRepository jpaRepository) {
		this.jpaRepository = jpaRepository;
	}

	@Override
	public Order save(Order order) {
		OrderEntity entity = new OrderEntity();
		for (OrderItem item : order.items()) {
			entity.addItem(new OrderItemEntity(item.dishId(), item.dishName(), item.unitPriceCents(), item.quantity()));
		}
		OrderEntity saved = jpaRepository.save(entity);
		return toDomain(saved);
	}

	private static Order toDomain(OrderEntity entity) {
		List<OrderItem> items = entity.getItems().stream()
				.map(item -> new OrderItem(item.getDishId(), item.getDishName(), item.getUnitPriceCents(), item.getQuantity()))
				.toList();
		return new Order(entity.getId(), items);
	}
}
