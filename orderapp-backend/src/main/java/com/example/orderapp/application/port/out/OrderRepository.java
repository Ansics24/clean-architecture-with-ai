package com.example.orderapp.application.port.out;

import com.example.orderapp.domain.Order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {

	Order save(Order order);

	List<Order> findAll();

	Optional<Order> findById(Long id);
}
