package com.example.orderapp.ordering.adapter.in.web;

import com.example.orderapp.ordering.application.ListMenuUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dishes")
class MenuController {

	record DishResponse(long id, String name, String category, int priceCents) {
	}

	private final ListMenuUseCase listMenu;

	MenuController(ListMenuUseCase listMenu) {
		this.listMenu = listMenu;
	}

	@GetMapping
	List<DishResponse> dishes() {
		return listMenu.listMenu().stream()
				.map(d -> new DishResponse(d.id(), d.name(), d.category(), d.priceCents()))
				.toList();
	}
}
