# SubmitOrder plan

Read specs/submit-order.md, the package-info.java files in the backend, and the README.md files in orderapp-frontend/src. Write an implementation plan for this specification as a numbered list of steps. For each step, name its purpose, the files you create or change, and the package or folder each file belongs to. Do not write any code. When I approve the plan, your only task is to save it as specs/submit-order-plan.md.

## Manual introduced mistake in plan
Create OrderController in adapter.web. It receives the table number, the dishes, and the quantities. It looks up the price of each dish, calculates the total price, and passes the order with the total to SubmitOrderUseCase.

# Correction of SubmitOrder plan

The step for OrderController breaks our structure. The controller only translates the web request and calls the use case. The total price is a business rule, so the Order entity in the domain package calculates it. Correct this step and every other step that depends on it. Keep all other steps as they are.
