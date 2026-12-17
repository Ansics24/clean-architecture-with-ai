package com.example.orderapp.adapter.in.web;

import com.example.orderapp.application.MenuService;
import com.example.orderapp.domain.Dish;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dishes")
class DishController {

	private final MenuService menuService;

	DishController(MenuService menuService) {
		this.menuService = menuService;
	}

	@GetMapping
	List<DishResponse> listDishes() {
		return menuService.listDishes().stream().map(DishController::toResponse).toList();
	}

	private static DishResponse toResponse(Dish dish) {
		return new DishResponse(dish.id(), dish.name(), dish.priceCents());
	}

	record DishResponse(Long id, String name, int priceCents) {
	}
}
