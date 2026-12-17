package com.example.orderapp.application.port.out;

import com.example.orderapp.domain.Order;

public interface OrderRepository {

	Order save(Order order);
}
