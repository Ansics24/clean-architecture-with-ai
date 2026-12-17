package com.example.orderapp.order;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class Order {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "placed_at", nullable = false)
	private Instant placedAt;

	@Column(nullable = false)
	private boolean paid;

	// Reference the payment provider assigned when the bill was paid.
	@Column(name = "payment_reference", length = 100)
	private String paymentReference;

	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<OrderItem> items = new ArrayList<>();

	protected Order() {
	}

	public Order(Instant placedAt) {
		this.placedAt = placedAt;
	}

	public void addItem(OrderItem item) {
		items.add(item);
	}

	public int totalCents() {
		return items.stream().mapToInt(OrderItem::lineTotalCents).sum();
	}

	public void markPaid(String paymentReference) {
		this.paid = true;
		this.paymentReference = paymentReference;
	}

	public Long getId() {
		return id;
	}

	public Instant getPlacedAt() {
		return placedAt;
	}

	public boolean isPaid() {
		return paid;
	}

	public String getPaymentReference() {
		return paymentReference;
	}

	public List<OrderItem> getItems() {
		return List.copyOf(items);
	}
}
