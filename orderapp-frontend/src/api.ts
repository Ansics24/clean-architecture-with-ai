export interface Dish {
  id: number
  name: string
  priceCents: number
}

export interface OrderItem {
  id: number
  dishId: number
  dishName: string
  unitPriceCents: number
  quantity: number
  lineTotalCents: number
  done: boolean
}

export interface Order {
  id: number
  items: OrderItem[]
  totalCents: number
  paid: boolean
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

export async function fetchOpenOrders(): Promise<Order[]> {
  const response = await fetch('/api/orders/open')
  if (!response.ok) {
    throw new Error('The open orders could not be loaded.')
  }
  return response.json()
}

export async function markItemDone(orderId: number, itemId: number): Promise<Order> {
  const response = await fetch(`/api/orders/${orderId}/items/${itemId}/done`, { method: 'POST' })
  if (!response.ok) {
    const problem = await response.json().catch(() => undefined)
    throw new Error(problem?.detail ?? 'The item could not be marked as done.')
  }
  return response.json()
}

export async function payOrder(orderId: number): Promise<Order> {
  const response = await fetch(`/api/orders/${orderId}/pay`, { method: 'POST' })
  if (!response.ok) {
    const problem = await response.json().catch(() => undefined)
    throw new Error(problem?.detail ?? 'The payment could not be completed.')
  }
  return response.json()
}
