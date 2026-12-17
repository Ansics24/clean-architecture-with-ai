package com.example.orderapp.adapter.out.persistence;

import com.example.orderapp.application.port.out.DishRepository;
import com.example.orderapp.domain.Dish;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
class DishPersistenceAdapter implements DishRepository {

	private final DishJpaRepository jpaRepository;

	DishPersistenceAdapter(DishJpaRepository jpaRepository) {
		this.jpaRepository = jpaRepository;
	}

	@Override
	public List<Dish> findAll() {
		return jpaRepository.findAll().stream().map(DishPersistenceAdapter::toDomain).toList();
	}

	@Override
	public Optional<Dish> findById(Long id) {
		return jpaRepository.findById(id).map(DishPersistenceAdapter::toDomain);
	}

	private static Dish toDomain(DishEntity entity) {
		return new Dish(entity.getId(), entity.getName(), entity.getPriceCents(), entity.isDrink());
	}
}
