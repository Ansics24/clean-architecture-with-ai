export interface Dish {
  id: number
  name: string
  priceCents: number
}

export interface OrderItem {
  dishId: number
  dishName: string
  unitPriceCents: number
  quantity: number
  lineTotalCents: number
}

export interface Order {
  id: number
  items: OrderItem[]
  totalCents: number
}

export interface OrderItemRequest {
  dishId: number
  quantity: number
}

export async function fetchDishes(): Promise<Dish[]> {
  const response = await fetch('/api/dishes')
  if (!response.ok) {
    throw new Error('The menu could not be loaded.')
  }
  return response.json()
}

export async function placeOrder(items: OrderItemRequest[]): Promise<Order> {
  const response = await fetch('/api/orders', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ items }),
  })
  if (!response.ok) {
    // Backend errors are ProblemDetail objects with a human-readable "detail".
    const problem = await response.json().catch(() => undefined)
    throw new Error(problem?.detail ?? 'The order could not be sent.')
  }
  return response.json()
}
