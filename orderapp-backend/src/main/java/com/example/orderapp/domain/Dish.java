package com.example.orderapp.domain;

public record Dish(Long id, String name, int priceCents, boolean drink) {

	/** Happy hour gives twenty percent off all drinks. */
	private static final int HAPPY_HOUR_PERCENT_PAID = 80;

	/**
	 * The unit price a guest pays for this dish. During happy hour drinks cost twenty percent less;
	 * the division rounds down to whole cents.
	 */
	public int unitPriceCents(boolean happyHour) {
		if (happyHour && drink) {
			return priceCents * HAPPY_HOUR_PERCENT_PAID / 100;
		}
		return priceCents;
	}
}
