package com.example.orderapp.adapter.out.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
class OrderEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("id")
	private List<OrderItemEntity> items = new ArrayList<>();

	protected OrderEntity() {
	}

	Long getId() {
		return id;
	}

	List<OrderItemEntity> getItems() {
		return items;
	}

	void addItem(OrderItemEntity item) {
		items.add(item);
		item.setOrder(this);
	}
}
