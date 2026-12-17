package com.example.orderapp.menu;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dishes")
public class DishController {

	private final DishRepository dishes;

	public DishController(DishRepository dishes) {
		this.dishes = dishes;
	}

	@GetMapping
	public List<DishResponse> listDishes() {
		return dishes.findAllByOrderByNameAsc().stream()
				.map(d -> new DishResponse(d.getId(), d.getName(), d.getPriceCents()))
				.toList();
	}

	public record DishResponse(Long id, String name, int priceCents) {
	}

}
