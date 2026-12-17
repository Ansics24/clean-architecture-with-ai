package com.example.orderapp.application.port.out;

import com.example.orderapp.domain.Dish;

import java.util.List;
import java.util.Optional;

public interface DishRepository {

	List<Dish> findAll();

	Optional<Dish> findById(Long id);
}
