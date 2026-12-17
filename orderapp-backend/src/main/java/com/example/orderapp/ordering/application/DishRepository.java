package com.example.orderapp.ordering.application;

import com.example.orderapp.ordering.domain.Dish;

import java.util.Collection;
import java.util.List;

public interface DishRepository {

	List<Dish> findAll();

	List<Dish> findAllById(Collection<Long> ids);
}
