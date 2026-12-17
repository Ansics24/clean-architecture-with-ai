package com.example.orderapp.application;

import com.example.orderapp.application.port.out.OrderRepository;
import com.example.orderapp.application.port.out.PaymentProvider;
import com.example.orderapp.domain.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

	private final OrderRepository orderRepository;
	private final PaymentProvider paymentProvider;

	public PaymentService(OrderRepository orderRepository, PaymentProvider paymentProvider) {
		this.orderRepository = orderRepository;
		this.paymentProvider = paymentProvider;
	}

	/**
	 * Pays the whole order through the payment provider. The provider is only charged for orders that
	 * are not paid yet, so a second request for the same order cannot charge the guest twice.
	 */
	@Transactional
	public Order payOrder(Long orderId) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new IllegalArgumentException("Unknown order: " + orderId));
		if (order.paid()) {
			throw new IllegalArgumentException("Order " + orderId + " has already been paid");
		}
		String reference = paymentProvider.charge(orderId, order.totalCents());
		return orderRepository.save(order.markPaid(reference));
	}
}
