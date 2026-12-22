# Submit Order

## Goal
A guest submits an Order from a table, so that the kitchen can prepare it

## Constraints
- The domain imports no framework
- the frontend send the table number, the dishes and the quantities, but no prices
- Payment is no part of this feature

## Acceptance criteria
1. An order without dishes is rejected an not saved
2. the backend calculates the total price. Example: Two coffees at 3.00 euros each, give a total price of 6.00 euros.
3. After a guest submits an order, the kitchen sees it in the list of open orders, with the table number and the dishes