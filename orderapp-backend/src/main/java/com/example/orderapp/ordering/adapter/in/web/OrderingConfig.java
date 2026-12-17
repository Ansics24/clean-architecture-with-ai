package com.example.orderapp.ordering.adapter.in.web;

import com.example.orderapp.ordering.application.DishRepository;
import com.example.orderapp.ordering.application.ListMenuUseCase;
import com.example.orderapp.ordering.application.OrderRepository;
import com.example.orderapp.ordering.application.PlaceOrderUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
class OrderingConfig {

	@Bean
	Clock clock() {
		return Clock.systemUTC();
	}

	@Bean
	ListMenuUseCase listMenuUseCase(DishRepository dishes) {
		return new ListMenuUseCase(dishes);
	}

	@Bean
	PlaceOrderUseCase placeOrderUseCase(DishRepository dishes, OrderRepository orders, Clock clock) {
		return new PlaceOrderUseCase(dishes, orders, clock);
	}
}
