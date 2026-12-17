package com.example.orderapp.ordering.application;

import com.example.orderapp.ordering.domain.Order;

public interface OrderRepository {

	Order save(Order order);
}
