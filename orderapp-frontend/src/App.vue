<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import KitchenView from './KitchenView.vue'

interface Dish {
  id: number
  name: string
  priceCents: number
}

interface PlacedOrder {
  id: number
  totalCents: number
  paid: boolean
}

// Which screen is shown: the guest ordering screen or the kitchen screen.
const view = ref<'guest' | 'kitchen'>('guest')

const dishes = ref<Dish[]>([])
const loadError = ref('')

// Cart: dish id -> quantity. It lives in the browser until the order is sent.
const cart = ref<Record<number, number>>({})
const sending = ref(false)
const sendError = ref('')

// Orders sent in this session, oldest first. Each one can be paid separately.
const placedOrders = ref<PlacedOrder[]>([])
const payingOrderId = ref<number | null>(null)
const payError = ref('')

const cartLines = computed(() =>
  dishes.value
    .filter((dish) => (cart.value[dish.id] ?? 0) > 0)
    .map((dish) => ({ dish, quantity: cart.value[dish.id] ?? 0 })),
)

const cartTotalCents = computed(() =>
  cartLines.value.reduce((sum, line) => sum + line.dish.priceCents * line.quantity, 0),
)

function formatPrice(cents: number): string {
  return `${(cents / 100).toFixed(2)} €`
}

function addToCart(dishId: number) {
  cart.value = { ...cart.value, [dishId]: (cart.value[dishId] ?? 0) + 1 }
}

function removeFromCart(dishId: number) {
  const quantity = (cart.value[dishId] ?? 0) - 1
  const next = { ...cart.value }
  if (quantity > 0) {
    next[dishId] = quantity
  } else {
    delete next[dishId]
  }
  cart.value = next
}

async function loadDishes() {
  try {
    const response = await fetch('/api/dishes')
    if (!response.ok) throw new Error(`HTTP ${response.status}`)
    dishes.value = await response.json()
  } catch {
    loadError.value = 'The menu could not be loaded.'
  }
}

async function sendOrder() {
  sending.value = true
  sendError.value = ''
  try {
    const response = await fetch('/api/orders', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        items: cartLines.value.map((line) => ({ dishId: line.dish.id, quantity: line.quantity })),
      }),
    })
    if (!response.ok) {
      const body = await response.json().catch(() => null)
      throw new Error(body?.message ?? `HTTP ${response.status}`)
    }
    const order = await response.json()
    placedOrders.value = [...placedOrders.value, { id: order.id, totalCents: order.totalCents, paid: order.paid }]
    cart.value = {}
  } catch (error) {
    const reason = error instanceof Error ? error.message : String(error)
    sendError.value = `The order could not be sent: ${reason}`
  } finally {
    sending.value = false
  }
}

async function payOrder(order: PlacedOrder) {
  payingOrderId.value = order.id
  payError.value = ''
  try {
    const response = await fetch(`/api/orders/${order.id}/payment`, { method: 'POST' })
    if (!response.ok) {
      const body = await response.json().catch(() => null)
      throw new Error(body?.message ?? `HTTP ${response.status}`)
    }
    const paidOrder = await response.json()
    placedOrders.value = placedOrders.value.map((o) =>
      o.id === paidOrder.id ? { ...o, paid: paidOrder.paid } : o,
    )
  } catch (error) {
    const reason = error instanceof Error ? error.message : String(error)
    payError.value = `Order #${order.id} could not be paid: ${reason}`
  } finally {
    payingOrderId.value = null
  }
}

onMounted(loadDishes)
</script>

<template>
  <main>
    <h1>orderapp</h1>

    <nav>
      <button type="button" :aria-pressed="view === 'guest'" @click="view = 'guest'">Guests</button>
      <button type="button" :aria-pressed="view === 'kitchen'" @click="view = 'kitchen'">Kitchen</button>
    </nav>

    <KitchenView v-if="view === 'kitchen'" />

    <template v-else>
    <section>
      <h2>Menu</h2>
      <p v-if="loadError" role="alert">{{ loadError }}</p>
      <ul class="menu">
        <li v-for="dish in dishes" :key="dish.id">
          <span>{{ dish.name }}</span>
          <span>{{ formatPrice(dish.priceCents) }}</span>
          <button type="button" @click="addToCart(dish.id)">Add</button>
        </li>
      </ul>
    </section>

    <section>
      <h2>Cart</h2>
      <p v-if="cartLines.length === 0">Your cart is empty.</p>
      <ul v-else class="cart">
        <li v-for="line in cartLines" :key="line.dish.id">
          <span>{{ line.quantity }} × {{ line.dish.name }}</span>
          <span>{{ formatPrice(line.dish.priceCents * line.quantity) }}</span>
          <button type="button" aria-label="Remove one" @click="removeFromCart(line.dish.id)">−</button>
          <button type="button" aria-label="Add one" @click="addToCart(line.dish.id)">+</button>
        </li>
      </ul>
      <p v-if="cartLines.length > 0"><strong>Total: {{ formatPrice(cartTotalCents) }}</strong></p>
      <button
        type="button"
        :disabled="cartLines.length === 0 || sending"
        @click="sendOrder"
      >
        {{ sending ? 'Sending…' : 'Send order' }}
      </button>
      <p v-if="sendError" role="alert">{{ sendError }}</p>
    </section>

    <section>
      <h2>Bill</h2>
      <p v-if="payError" role="alert">{{ payError }}</p>
      <p v-if="placedOrders.length === 0">No orders sent yet.</p>
      <ul v-else class="cart">
        <li v-for="order in placedOrders" :key="order.id">
          <span>Order #{{ order.id }}</span>
          <span>{{ formatPrice(order.totalCents) }}</span>
          <span v-if="order.paid" role="status">Paid</span>
          <button
            v-else
            type="button"
            :disabled="payingOrderId !== null"
            @click="payOrder(order)"
          >
            {{ payingOrderId === order.id ? 'Paying…' : 'Pay' }}
          </button>
        </li>
      </ul>
    </section>
    </template>
  </main>
</template>

<style scoped>
ul {
  list-style: none;
  padding: 0;
}

li {
  display: flex;
  gap: 1rem;
  align-items: center;
  padding: 0.25rem 0;
}

li span:first-child {
  flex: 1;
}
</style>
