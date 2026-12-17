package com.example.orderapp.ordering.adapter.out.persistence;

import com.example.orderapp.ordering.application.OrderRepository;
import com.example.orderapp.ordering.domain.Order;
import com.example.orderapp.ordering.domain.OrderItem;
import com.example.orderapp.ordering.domain.Payment;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
class JpaOrderRepository implements OrderRepository {

	private final OrderJpaRepository jpa;

	JpaOrderRepository(OrderJpaRepository jpa) {
		this.jpa = jpa;
	}

	@Override
	public Order save(Order order) {
		OrderEntity entity = order.id() == null ? new OrderEntity() : jpa.getReferenceById(order.id());
		entity.placedAt = order.placedAt();
		entity.paidAt = order.payment() == null ? null : order.payment().paidAt();
		entity.paymentReference = order.payment() == null ? null : order.payment().reference();
		if (order.id() == null) {
			for (OrderItem item : order.items()) {
				OrderItemEntity ie = new OrderItemEntity();
				ie.dishId = item.dishId();
				ie.dishName = item.dishName();
				ie.unitPriceCents = item.unitPriceCents();
				ie.quantity = item.quantity();
				ie.done = item.done();
				entity.items.add(ie);
			}
		} else {
			// Orders are immutable after placement except for the kitchen's done flags.
			for (OrderItemEntity ie : entity.items) {
				order.items().stream().filter(i -> i.dishId() == ie.dishId).findFirst()
						.ifPresent(i -> ie.done = i.done());
			}
		}
		return toDomain(jpa.save(entity));
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<Order> findById(long id) {
		return jpa.findById(id).map(JpaOrderRepository::toDomain);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Order> findOpen() {
		return jpa.findOpen().stream().map(JpaOrderRepository::toDomain).toList();
	}

	private static Order toDomain(OrderEntity e) {
		List<OrderItem> items = e.items.stream()
				.map(i -> new OrderItem(i.dishId, i.dishName, i.unitPriceCents, i.quantity, i.done)).toList();
		Payment payment = e.paymentReference == null ? null : new Payment(e.paymentReference, e.paidAt);
		return new Order(e.id, items, e.placedAt, payment);
	}
}
