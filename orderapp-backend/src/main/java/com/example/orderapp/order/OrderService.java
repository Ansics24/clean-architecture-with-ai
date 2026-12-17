package com.example.orderapp.order;

import java.time.Clock;
import java.util.List;

import com.example.orderapp.menu.Dish;
import com.example.orderapp.menu.DishRepository;
import com.example.orderapp.menu.HappyHourPricing;
import com.example.orderapp.payment.PaymentProvider;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

	private final OrderRepository orders;
	private final OrderItemRepository items;
	private final DishRepository dishes;
	private final Clock clock;
	private final PaymentProvider paymentProvider;
	private final HappyHourPricing pricing;

	public OrderService(OrderRepository orders, OrderItemRepository items, DishRepository dishes, Clock clock,
			PaymentProvider paymentProvider, HappyHourPricing pricing) {
		this.orders = orders;
		this.items = items;
		this.dishes = dishes;
		this.clock = clock;
		this.paymentProvider = paymentProvider;
		this.pricing = pricing;
	}

	/**
	 * Charges the total of an order through the payment provider and marks the order as paid.
	 *
	 * @throws IllegalArgumentException if the order does not exist
	 * @throws IllegalStateException if the order is already paid
	 * @throws com.example.orderapp.payment.PaymentFailedException if the provider does not accept the payment
	 */
	@Transactional
	public Order payOrder(long orderId) {
		Order order = orders.findById(orderId)
				.orElseThrow(() -> new IllegalArgumentException("Unknown order: " + orderId));
		if (order.isPaid()) {
			throw new IllegalStateException("Order " + orderId + " is already paid.");
		}
		String reference = paymentProvider.charge(order.totalCents(), "Order #" + orderId);
		order.markPaid(reference);
		return order;
	}

	/**
	 * Returns the orders that still have items the kitchen has not finished, oldest first.
	 */
	@Transactional(readOnly = true)
	public List<Order> findOpenOrders() {
		return orders.findOpenOrders();
	}

	/**
	 * Marks an order item as done (or not done again).
	 *
	 * @throws IllegalArgumentException if the order item does not exist
	 */
	@Transactional
	public void setItemDone(long itemId, boolean done) {
		OrderItem item = items.findById(itemId)
				.orElseThrow(() -> new IllegalArgumentException("Unknown order item: " + itemId));
		item.setDone(done);
	}

	/**
	 * Stores a new order with the given lines.
	 *
	 * @throws IllegalArgumentException if there are no lines, a quantity is below 1, or a dish does not exist
	 */
	@Transactional
	public Order placeOrder(List<OrderLine> lines) {
		if (lines == null || lines.isEmpty()) {
			throw new IllegalArgumentException("An order needs at least one dish.");
		}
		Order order = new Order(clock.instant());
		for (OrderLine line : lines) {
			if (line.quantity() < 1) {
				throw new IllegalArgumentException("Quantity must be at least 1.");
			}
			Dish dish = dishes.findById(line.dishId())
					.orElseThrow(() -> new IllegalArgumentException("Unknown dish: " + line.dishId()));
			// The price is fixed here, so the order keeps it even if happy hour ends later.
			order.addItem(new OrderItem(order, dish, pricing.unitPriceCents(dish), line.quantity()));
		}
		return orders.save(order);
	}

	public record OrderLine(long dishId, int quantity) {
	}

}
