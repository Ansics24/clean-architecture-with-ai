package com.example.orderapp.menu;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Constructor;

import org.junit.jupiter.api.Test;

class HappyHourPricingTest {

	@Test
	void drinkCostsTwentyPercentLessDuringHappyHour() {
		HappyHourPricing pricing = new HappyHourPricing(true);

		assertThat(pricing.unitPriceCents(dish("Beer", 490, true))).isEqualTo(392);
		assertThat(pricing.unitPriceCents(dish("Espresso", 280, true))).isEqualTo(224);
	}

	@Test
	void foodIsNotDiscountedDuringHappyHour() {
		HappyHourPricing pricing = new HappyHourPricing(true);

		assertThat(pricing.unitPriceCents(dish("Beef Burger", 1490, false))).isEqualTo(1490);
	}

	@Test
	void nothingIsDiscountedWhenHappyHourIsDisabled() {
		HappyHourPricing pricing = new HappyHourPricing(false);

		assertThat(pricing.unitPriceCents(dish("Beer", 490, true))).isEqualTo(490);
		assertThat(pricing.unitPriceCents(dish("Beef Burger", 1490, false))).isEqualTo(1490);
	}

	private static Dish dish(String name, int priceCents, boolean drink) {
		try {
			Constructor<Dish> constructor = Dish.class.getDeclaredConstructor();
			constructor.setAccessible(true);
			Dish dish = constructor.newInstance();
			setField(dish, "name", name);
			setField(dish, "priceCents", priceCents);
			setField(dish, "drink", drink);
			return dish;
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	private static void setField(Dish dish, String field, Object value) throws ReflectiveOperationException {
		var f = Dish.class.getDeclaredField(field);
		f.setAccessible(true);
		f.set(dish, value);
	}
}
