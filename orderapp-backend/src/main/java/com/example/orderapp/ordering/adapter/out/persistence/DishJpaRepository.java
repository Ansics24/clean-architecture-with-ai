package com.example.orderapp.ordering.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface DishJpaRepository extends JpaRepository<DishEntity, Long> {
}
