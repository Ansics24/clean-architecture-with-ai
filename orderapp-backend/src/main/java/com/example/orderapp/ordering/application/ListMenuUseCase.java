package com.example.orderapp.ordering.application;

import com.example.orderapp.ordering.domain.Dish;

import java.util.List;

public class ListMenuUseCase {

	private final DishRepository dishes;

	public ListMenuUseCase(DishRepository dishes) {
		this.dishes = dishes;
	}

	public List<Dish> listMenu() {
		return dishes.findAll();
	}
}
