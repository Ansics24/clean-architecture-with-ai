package com.example.orderapp.ordering.adapter.out.persistence;

import com.example.orderapp.ordering.application.DishRepository;
import com.example.orderapp.ordering.domain.Dish;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
class JpaDishRepository implements DishRepository {

	private final DishJpaRepository jpa;

	JpaDishRepository(DishJpaRepository jpa) {
		this.jpa = jpa;
	}

	@Override
	public List<Dish> findAll() {
		return jpa.findAll(Sort.by("id")).stream().map(JpaDishRepository::toDomain).toList();
	}

	@Override
	public List<Dish> findAllById(Collection<Long> ids) {
		return jpa.findAllById(ids).stream().map(JpaDishRepository::toDomain).toList();
	}

	private static Dish toDomain(DishEntity e) {
		return new Dish(e.id, e.name, e.category, e.priceCents);
	}
}
