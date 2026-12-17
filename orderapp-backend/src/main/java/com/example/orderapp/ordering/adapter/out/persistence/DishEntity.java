package com.example.orderapp.ordering.adapter.out.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "dish")
class DishEntity {

	@Id
	Long id;
	String name;
	String category;
	int priceCents;

	protected DishEntity() {
	}
}
