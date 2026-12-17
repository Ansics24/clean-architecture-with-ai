package com.example.orderapp.menu;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Applies the happy hour discount: while happy hour is enabled, every drink costs
 * {@link #DISCOUNT_PERCENT} percent less. Food is never discounted.
 */
@Component
public class HappyHourPricing {

	static final int DISCOUNT_PERCENT = 20;

	private final boolean enabled;

	public HappyHourPricing(@Value("${orderapp.happy-hour.enabled:false}") boolean enabled) {
		this.enabled = enabled;
	}

	/** Returns the price a guest pays for one unit of the dish right now, in cents. */
	public int unitPriceCents(Dish dish) {
		if (!enabled || !dish.isDrink()) {
			return dish.getPriceCents();
		}
		return dish.getPriceCents() * (100 - DISCOUNT_PERCENT) / 100;
	}
}
