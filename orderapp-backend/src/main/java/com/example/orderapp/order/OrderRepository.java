package com.example.orderapp.order;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<Order, Long> {

	/** Orders with at least one item that the kitchen has not marked as done, oldest first. */
	@Query("select distinct o from Order o join o.items i where i.done = false order by o.placedAt asc")
	List<Order> findOpenOrders();

}
