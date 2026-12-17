package com.example.orderapp.ordering.application;

import com.example.orderapp.ordering.domain.Dish;
import com.example.orderapp.ordering.domain.HappyHour;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

public class ListMenuUseCase {

	private final DishRepository dishes;
	private final Clock clock;
	private final HappyHour happyHour;

	public ListMenuUseCase(DishRepository dishes, Clock clock, HappyHour happyHour) {
		this.dishes = dishes;
		this.clock = clock;
		this.happyHour = happyHour;
	}

	/** The menu with the prices that apply right now (including happy hour). */
	public List<Dish> listMenu() {
		Instant now = Instant.now(clock);
		return dishes.findAll().stream().map(d -> happyHour.apply(d, now)).toList();
	}
}
