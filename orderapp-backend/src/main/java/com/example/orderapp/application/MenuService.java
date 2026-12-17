package com.example.orderapp.application;

import com.example.orderapp.application.port.out.DishRepository;
import com.example.orderapp.domain.Dish;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuService {

	private final DishRepository dishRepository;

	public MenuService(DishRepository dishRepository) {
		this.dishRepository = dishRepository;
	}

	public List<Dish> listDishes() {
		return dishRepository.findAll();
	}
}
