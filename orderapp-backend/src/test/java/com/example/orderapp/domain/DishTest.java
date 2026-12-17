package com.example.orderapp.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DishTest {

	@Test
	void drinksCostTwentyPercentLessDuringHappyHour() {
		Dish cola = new Dish(5L, "Cola", 350, true);

		assertThat(cola.unitPriceCents(true)).isEqualTo(280);
		assertThat(cola.unitPriceCents(false)).isEqualTo(350);
	}

	@Test
	void foodIsNotDiscountedDuringHappyHour() {
		Dish pizza = new Dish(1L, "Margherita Pizza", 1290, false);

		assertThat(pizza.unitPriceCents(true)).isEqualTo(1290);
	}

	@Test
	void discountRoundsDownToWholeCents() {
		Dish beer = new Dish(7L, "Draft Beer", 421, true);

		assertThat(beer.unitPriceCents(true)).isEqualTo(336);
	}
}
