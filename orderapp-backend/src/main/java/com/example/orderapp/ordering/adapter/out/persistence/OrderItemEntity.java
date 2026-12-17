package com.example.orderapp.ordering.adapter.out.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_item")
class OrderItemEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	Long id;
	long dishId;
	String dishName;
	int unitPriceCents;
	int quantity;
	boolean done;

	protected OrderItemEntity() {
	}
}
