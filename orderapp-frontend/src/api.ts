export interface Dish {
  id: number
  name: string
  category: string
  priceCents: number
}

export interface PlacedOrder {
  id: number
  items: { dishId: number; dishName: string; unitPriceCents: number; quantity: number }[]
  totalCents: number
  placedAt: string
}

export async function fetchDishes(): Promise<Dish[]> {
  const res = await fetch('/api/dishes')
  if (!res.ok) throw new Error('Could not load the menu')
  return res.json()
}

export async function sendOrder(items: { dishId: number; quantity: number }[]): Promise<PlacedOrder> {
  const res = await fetch('/api/orders', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ items }),
  })
  if (!res.ok) {
    const body = await res.json().catch(() => null)
    throw new Error(body?.message ?? 'Could not send the order')
  }
  return res.json()
}

export const formatPrice = (cents: number) => `€${(cents / 100).toFixed(2)}`
