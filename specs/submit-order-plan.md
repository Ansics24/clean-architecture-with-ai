# Submit Order: implementation plan

## Context
`specs/submit-order.md` asks that a guest can submit an Order from a table and that the kitchen sees it. The project is a starter: the backend has only `package-info.java` files, the frontend has only `domain/order.ts` and `application/ports/OrderApi.ts`, and there is no menu.

Decisions taken:
- The menu is seeded in PostgreSQL and served by the backend.
- The scope includes an API and a kitchen screen.
- The table number comes from the URL (`?table=4`).

Assumptions beyond the spec:
- A quantity below 1, a table number below 1 and an unknown dish are also rejected.
- Every saved order is "open". Closing orders is not part of this feature.
- An order keeps the dish name and unit price from the time of ordering.

Path shorthands:
- `BE` = `orderapp-backend/src/main/java/com/example/orderapp`
- `BT` = `orderapp-backend/src/test/java/com/example/orderapp`
- `FE` = `orderapp-frontend/src`

## Steps

### Backend

1. **Domain model and rules** (criteria 1 and 2)
   - Package `com.example.orderapp.domain`, plain Java only.
   - Create `BE/domain/MenuItem.java` (id, name, price as `BigDecimal`).
   - Create `BE/domain/OrderLine.java` (menu item id, name, unit price, quantity).
   - Create `BE/domain/Order.java` (id, table number, lines, total price). It rejects an order without lines and calculates the total itself.
   - Create `BE/domain/InvalidOrderException.java`.

2. **Domain tests**
   - Create `BT/domain/OrderTest.java`: an empty order is rejected, two coffees at 3.00 give 6.00, and invalid quantity and table number are rejected.

3. **Use cases and ports**
   - Package `com.example.orderapp.application`, imports only plain Java and the domain.
   - Create the ports `BE/application/OrderRepository.java` (save, find open) and `BE/application/MenuRepository.java` (find all, find by ids).
   - Create `BE/application/SubmitOrderUseCase.java`: takes the table number, menu item ids and quantities, looks up the prices, builds the `Order` and saves it.
   - Create `BE/application/ListOpenOrdersUseCase.java` and `BE/application/GetMenuUseCase.java`.

4. **Use case tests**
   - Create `BT/application/SubmitOrderUseCaseTest.java` with in-memory fake ports: a rejected order is not saved, prices come from the menu, and an unknown dish is rejected.

5. **Database schema and menu data**
   - Folder `orderapp-backend/src/main/resources`.
   - Create `schema.sql` (tables `menu_item`, `orders`, `order_line`) and `data.sql` (a few dishes, including coffee at 3.00). Both must be safe to run again on every start.
   - Change `application.properties`: `spring.sql.init.mode=always`. `ddl-auto=none` stays.

6. **Persistence adapter**
   - Package `com.example.orderapp.adapter.persistence`.
   - Create the JPA entities `MenuItemEntity.java`, `OrderEntity.java` and `OrderLineEntity.java`, kept separate from the domain classes.
   - Create the Spring Data interfaces `SpringDataMenuItemRepository.java` and `SpringDataOrderRepository.java`.
   - Create `JpaOrderRepository.java` and `JpaMenuRepository.java`. They implement the ports and map between entities and domain.

7. **Web adapter** (criterion 3)
   - Package `com.example.orderapp.adapter.web`.
   - Create `OrderController.java`. It only translates web requests and calls use cases. It looks up no prices and calculates nothing.
     - `POST /api/orders` passes the table number, menu item ids and quantities to `SubmitOrderUseCase`, and answers 201 with the returned `Order` as an `OrderResponse`. The total price in it was calculated by `Order` (step 1).
     - `GET /api/orders/open` calls `ListOpenOrdersUseCase` and returns the open orders with table number and dishes.
   - Create `MenuController.java`: `GET /api/menu`.
   - Create the DTOs `SubmitOrderRequest.java` (table number, menu item ids, quantities, **no prices**), `OrderResponse.java` and `MenuItemResponse.java`.
   - Create `ApiExceptionHandler.java`: maps `InvalidOrderException` to 400.

8. **Wiring**
   - Package `com.example.orderapp`, outside the layers.
   - Create `BE/UseCaseConfiguration.java`, which declares the use cases as beans so that `application` stays free of Spring.

9. **Adapter tests**
   - Create `BT/adapter/web/OrderControllerTest.java`: status codes and JSON shape.
   - Create `BT/adapter/persistence/JpaOrderRepositoryTest.java`: save and reload against the running PostgreSQL.

### Frontend

10. **Domain types**
    - Folder `FE/domain`.
    - Change `order.ts`: add `MenuItem`, and give the lines of a returned `Order` a dish name. The submitted `OrderLine` stays `menuItemId` and `quantity`.

11. **Port and use case functions**
    - Folder `FE/application/ports`: change `OrderApi.ts` to add `getMenu` and `getOpenOrders`.
    - Folder `FE/application`: create `submitOrder.ts`, `getMenu.ts` and `getOpenOrders.ts`. Each receives the `OrderApi` port. `submitOrder` does not calculate prices.

12. **HTTP adapter**
    - Folder `FE/adapters/api`: create `HttpOrderApi.ts`, which implements `OrderApi` with `fetch`.
    - Folder `orderapp-frontend`: change `vite.config.ts` to proxy `/api` to port 8080, so no CORS setup is needed.

13. **Components**
    - Folder `FE/components`.
    - Create `useCases.ts`: typed injection keys, importing only Vue and application.
    - Create `OrderView.vue`: shows the menu, sets quantities, submits, and displays the total price or the error returned by the backend.
    - Create `KitchenView.vue`: lists open orders with table number, dishes and quantities, and refreshes every few seconds.

14. **Composition**
    - Folder `FE`.
    - Change `main.ts`: create `HttpOrderApi`, bind the use cases and provide them to the components. This is the only place that imports an adapter.
    - Change `App.vue`: show `KitchenView` for `?view=kitchen`, otherwise `OrderView` with the number from `?table=`. Show a message if the table number is missing or invalid. No router is added.

`FE/adapters/store` stays unchanged, because no state is shared between screens.

## Verification
1. `docker compose up -d`, then `./mvnw test` in `orderapp-backend`.
2. `npm run build` in `orderapp-frontend` (type check and build).
3. Start backend and frontend. At `http://localhost:5173/?table=4` order two coffees and expect a total of 6.00 euros.
4. At `http://localhost:5173/?view=kitchen` expect table 4 with 2 × coffee.
5. `POST /api/orders` with no lines: expect 400, and `GET /api/orders/open` unchanged.
6. Check imports: `domain` and `application` contain no `org.springframework` or `jakarta`, and `FE/components` imports nothing from `adapters`.
