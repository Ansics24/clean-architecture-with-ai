package com.example.orderapp.ordering.application;

import com.example.orderapp.ordering.domain.Order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {

	/** Inserts the order if it has no id yet, otherwise updates the stored order. */
	Order save(Order order);

	Optional<Order> findById(long id);

	/** Orders with at least one item not yet done, oldest first. */
	List<Order> findOpen();
}
