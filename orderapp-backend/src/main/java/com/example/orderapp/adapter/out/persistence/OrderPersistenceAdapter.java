package com.example.orderapp.adapter.out.persistence;

import com.example.orderapp.application.port.out.OrderRepository;
import com.example.orderapp.domain.Order;
import com.example.orderapp.domain.OrderItem;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
class OrderPersistenceAdapter implements OrderRepository {

	private final OrderJpaRepository jpaRepository;

	OrderPersistenceAdapter(OrderJpaRepository jpaRepository) {
		this.jpaRepository = jpaRepository;
	}

	@Override
	public Order save(Order order) {
		OrderEntity entity = order.id() == null ? newEntity(order) : updateExisting(order);
		return toDomain(jpaRepository.save(entity));
	}

	@Override
	public List<Order> findAll() {
		return jpaRepository.findAll().stream().map(OrderPersistenceAdapter::toDomain).toList();
	}

	@Override
	public Optional<Order> findById(Long id) {
		return jpaRepository.findById(id).map(OrderPersistenceAdapter::toDomain);
	}

	private static OrderEntity newEntity(Order order) {
		OrderEntity entity = new OrderEntity();
		for (OrderItem item : order.items()) {
			entity.addItem(new OrderItemEntity(item.dishId(), item.dishName(), item.unitPriceCents(), item.quantity()));
		}
		return entity;
	}

	/** Existing orders only change their done flags and payment; items are never added or removed after placing. */
	private OrderEntity updateExisting(Order order) {
		OrderEntity entity = jpaRepository.findById(order.id())
				.orElseThrow(() -> new IllegalArgumentException("Unknown order: " + order.id()));
		for (OrderItem item : order.items()) {
			entity.getItems().stream()
					.filter(existing -> existing.getId().equals(item.id()))
					.findFirst()
					.ifPresent(existing -> existing.setDone(item.done()));
		}
		if (order.paid() && !entity.isPaid()) {
			entity.recordPayment(order.paymentReference());
		}
		return entity;
	}

	private static Order toDomain(OrderEntity entity) {
		List<OrderItem> items = entity.getItems().stream()
				.map(item -> new OrderItem(item.getId(), item.getDishId(), item.getDishName(),
						item.getUnitPriceCents(), item.getQuantity(), item.isDone()))
				.toList();
		return new Order(entity.getId(), items, entity.isPaid(), entity.getPaymentReference());
	}
}
