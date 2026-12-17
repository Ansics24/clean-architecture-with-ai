package com.example.orderapp.ordering.adapter.in.web;

import com.example.orderapp.ordering.application.DishRepository;
import com.example.orderapp.ordering.application.ListMenuUseCase;
import com.example.orderapp.ordering.application.ListOpenOrdersUseCase;
import com.example.orderapp.ordering.application.MarkItemDoneUseCase;
import com.example.orderapp.ordering.application.OrderRepository;
import com.example.orderapp.ordering.application.PayBillUseCase;
import com.example.orderapp.ordering.application.PaymentProvider;
import com.example.orderapp.ordering.application.PlaceOrderUseCase;
import com.example.orderapp.ordering.domain.HappyHour;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.LocalTime;
import java.time.ZoneId;

@Configuration
class OrderingConfig {

	@Bean
	Clock clock() {
		return Clock.systemUTC();
	}

	@Bean
	HappyHour happyHour(@Value("${orderapp.happy-hour.start:17:00}") LocalTime start,
			@Value("${orderapp.happy-hour.end:19:00}") LocalTime end,
			@Value("${orderapp.happy-hour.zone:Europe/Berlin}") ZoneId zone,
			@Value("${orderapp.happy-hour.discount-percent:20}") int discountPercent) {
		return new HappyHour(start, end, zone, discountPercent);
	}

	@Bean
	ListMenuUseCase listMenuUseCase(DishRepository dishes, Clock clock, HappyHour happyHour) {
		return new ListMenuUseCase(dishes, clock, happyHour);
	}

	@Bean
	PlaceOrderUseCase placeOrderUseCase(DishRepository dishes, OrderRepository orders, Clock clock,
			HappyHour happyHour) {
		return new PlaceOrderUseCase(dishes, orders, clock, happyHour);
	}

	@Bean
	ListOpenOrdersUseCase listOpenOrdersUseCase(OrderRepository orders) {
		return new ListOpenOrdersUseCase(orders);
	}

	@Bean
	MarkItemDoneUseCase markItemDoneUseCase(OrderRepository orders) {
		return new MarkItemDoneUseCase(orders);
	}

	@Bean
	PayBillUseCase payBillUseCase(OrderRepository orders, PaymentProvider paymentProvider, Clock clock) {
		return new PayBillUseCase(orders, paymentProvider, clock);
	}
}
