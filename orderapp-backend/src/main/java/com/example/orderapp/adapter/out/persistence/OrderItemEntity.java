package com.example.orderapp.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_item")
class OrderItemEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "order_id", nullable = false)
	private OrderEntity order;

	@Column(nullable = false)
	private Long dishId;

	@Column(nullable = false)
	private String dishName;

	@Column(nullable = false)
	private int unitPriceCents;

	@Column(nullable = false)
	private int quantity;

	protected OrderItemEntity() {
	}

	OrderItemEntity(Long dishId, String dishName, int unitPriceCents, int quantity) {
		this.dishId = dishId;
		this.dishName = dishName;
		this.unitPriceCents = unitPriceCents;
		this.quantity = quantity;
	}

	Long getId() {
		return id;
	}

	Long getDishId() {
		return dishId;
	}

	String getDishName() {
		return dishName;
	}

	int getUnitPriceCents() {
		return unitPriceCents;
	}

	int getQuantity() {
		return quantity;
	}

	void setOrder(OrderEntity order) {
		this.order = order;
	}
}
