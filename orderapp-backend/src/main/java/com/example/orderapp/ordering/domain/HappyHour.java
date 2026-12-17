package com.example.orderapp.ordering.domain;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;

/**
 * Happy hour: during a daily time window all drinks are discounted by a percentage.
 * The window is {@code [start, end)} in the restaurant's time zone.
 */
public record HappyHour(LocalTime start, LocalTime end, ZoneId zone, int discountPercent) {

	public static final String DRINKS_CATEGORY = "Drinks";

	public HappyHour {
		if (discountPercent < 0 || discountPercent > 100) {
			throw new IllegalArgumentException("Discount must be between 0 and 100 percent");
		}
	}

	public boolean isActive(Instant at) {
		LocalTime time = at.atZone(zone).toLocalTime();
		if (start.isBefore(end)) {
			return !time.isBefore(start) && time.isBefore(end);
		}
		// Window crossing midnight, e.g. 22:00-02:00
		return !time.isBefore(start) || time.isBefore(end);
	}

	/** The price to charge for the dish at the given moment. */
	public Dish apply(Dish dish, Instant at) {
		if (!DRINKS_CATEGORY.equalsIgnoreCase(dish.category()) || !isActive(at)) {
			return dish;
		}
		int discounted = Math.toIntExact(Math.round(dish.priceCents() * (100 - discountPercent) / 100.0));
		return new Dish(dish.id(), dish.name(), dish.category(), discounted);
	}
}
