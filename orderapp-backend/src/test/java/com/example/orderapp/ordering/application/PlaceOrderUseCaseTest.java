package com.example.orderapp.ordering.application;

import com.example.orderapp.ordering.domain.Dish;
import com.example.orderapp.ordering.domain.HappyHour;
import com.example.orderapp.ordering.domain.InvalidOrderException;
import com.example.orderapp.ordering.domain.Order;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlaceOrderUseCaseTest {

	private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");

	private final List<Dish> menu = List.of(new Dish(1, "Soup", "Starters", 650), new Dish(2, "Beer", "Drinks", 450));

	private final DishRepository dishes = new DishRepository() {
		public List<Dish> findAll() {
			return menu;
		}

		public List<Dish> findAllById(Collection<Long> ids) {
			return menu.stream().filter(d -> ids.contains(d.id())).toList();
		}
	};

	private final OrderRepository orders = new OrderRepository() {
		public Order save(Order o) {
			return new Order(42L, o.items(), o.placedAt());
		}

		public java.util.Optional<Order> findById(long id) {
			return java.util.Optional.empty();
		}

		public List<Order> findOpen() {
			return List.of();
		}
	};

	private static final HappyHour HAPPY_HOUR = new HappyHour(LocalTime.of(17, 0), LocalTime.of(19, 0), ZoneOffset.UTC,
			20);

	private final PlaceOrderUseCase useCase = new PlaceOrderUseCase(dishes, orders, Clock.fixed(NOW, ZoneOffset.UTC),
			HAPPY_HOUR);

	private PlaceOrderUseCase useCaseAt(String instant) {
		return new PlaceOrderUseCase(dishes, orders, Clock.fixed(Instant.parse(instant), ZoneOffset.UTC), HAPPY_HOUR);
	}

	@Test
	void drinksAreTwentyPercentCheaperDuringHappyHour() {
		Order order = useCaseAt("2026-01-01T17:30:00Z")
				.placeOrder(List.of(new PlaceOrderUseCase.Line(1, 1), new PlaceOrderUseCase.Line(2, 1)));

		assertEquals(650, order.items().get(0).unitPriceCents());
		assertEquals(360, order.items().get(1).unitPriceCents());
	}

	@Test
	void happyHourEndsAtEndTime() {
		Order order = useCaseAt("2026-01-01T19:00:00Z").placeOrder(List.of(new PlaceOrderUseCase.Line(2, 1)));

		assertEquals(450, order.items().get(0).unitPriceCents());
	}

	@Test
	void placesOrderWithServerSidePricesAndMergesDuplicates() {
		Order order = useCase.placeOrder(List.of(new PlaceOrderUseCase.Line(1, 1), new PlaceOrderUseCase.Line(2, 2),
				new PlaceOrderUseCase.Line(1, 1)));

		assertEquals(42L, order.id());
		assertEquals(NOW, order.placedAt());
		assertEquals(2, order.items().size());
		assertEquals(2, order.items().get(0).quantity());
		assertEquals(650 * 2 + 450 * 2, order.totalCents());
	}

	@Test
	void rejectsEmptyOrder() {
		assertThrows(InvalidOrderException.class, () -> useCase.placeOrder(List.of()));
	}

	@Test
	void rejectsUnknownDish() {
		assertThrows(InvalidOrderException.class, () -> useCase.placeOrder(List.of(new PlaceOrderUseCase.Line(99, 1))));
	}

	@Test
	void rejectsNonPositiveQuantity() {
		assertThrows(InvalidOrderException.class, () -> useCase.placeOrder(List.of(new PlaceOrderUseCase.Line(1, 0))));
	}
}
