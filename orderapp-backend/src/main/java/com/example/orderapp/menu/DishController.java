package com.example.orderapp.menu;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dishes")
public class DishController {

	private final DishRepository dishes;
	private final HappyHourPricing pricing;

	public DishController(DishRepository dishes, HappyHourPricing pricing) {
		this.dishes = dishes;
		this.pricing = pricing;
	}

	/** Lists the menu with the prices that apply right now (including happy hour). */
	@GetMapping
	public List<DishResponse> listDishes() {
		return dishes.findAllByOrderByNameAsc().stream()
				.map(d -> new DishResponse(d.getId(), d.getName(), pricing.unitPriceCents(d)))
				.toList();
	}

	public record DishResponse(Long id, String name, int priceCents) {
	}

}
