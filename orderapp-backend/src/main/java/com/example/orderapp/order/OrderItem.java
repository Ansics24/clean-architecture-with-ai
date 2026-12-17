package com.example.orderapp.order;

import com.example.orderapp.menu.Dish;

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
public class OrderItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "order_id", nullable = false)
	private Order order;

	@ManyToOne(optional = false)
	@JoinColumn(name = "dish_id", nullable = false)
	private Dish dish;

	// Name and price at the time of ordering, so later menu changes do not alter sent orders.
	@Column(name = "dish_name", nullable = false, length = 100)
	private String dishName;

	@Column(name = "unit_price_cents", nullable = false)
	private int unitPriceCents;

	@Column(nullable = false)
	private int quantity;

	// Set by the kitchen once the dish is ready.
	@Column(nullable = false)
	private boolean done;

	protected OrderItem() {
	}

	public OrderItem(Order order, Dish dish, int unitPriceCents, int quantity) {
		this.order = order;
		this.dish = dish;
		this.dishName = dish.getName();
		this.unitPriceCents = unitPriceCents;
		this.quantity = quantity;
	}

	public int lineTotalCents() {
		return unitPriceCents * quantity;
	}

	public Long getId() {
		return id;
	}

	public Dish getDish() {
		return dish;
	}

	public String getDishName() {
		return dishName;
	}

	public int getUnitPriceCents() {
		return unitPriceCents;
	}

	public int getQuantity() {
		return quantity;
	}

	public boolean isDone() {
		return done;
	}

	public void setDone(boolean done) {
		this.done = done;
	}
}
