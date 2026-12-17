<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { fetchDishes, placeOrder, type Dish, type Order } from './api'
import KitchenView from './KitchenView.vue'

const dishes = ref<Dish[]>([])
const menuError = ref('')

// Cart: dish id -> quantity. Only dishes with quantity > 0 are kept.
const cart = ref<Record<number, number>>({})
const sending = ref(false)
const orderError = ref('')
const placedOrder = ref<Order | null>(null)
const showKitchen = ref(false)

const currency = new Intl.NumberFormat('de-DE', { style: 'currency', currency: 'EUR' })
const formatPrice = (cents: number) => currency.format(cents / 100)

const cartLines = computed(() =>
  dishes.value
    .filter((dish) => (cart.value[dish.id] ?? 0) > 0)
    .map((dish) => ({
      dish,
      quantity: cart.value[dish.id],
      lineTotalCents: dish.priceCents * cart.value[dish.id],
    })),
)
const cartTotalCents = computed(() => cartLines.value.reduce((sum, line) => sum + line.lineTotalCents, 0))
const cartIsEmpty = computed(() => cartLines.value.length === 0)

function addToCart(dish: Dish) {
  placedOrder.value = null
  cart.value[dish.id] = (cart.value[dish.id] ?? 0) + 1
}

function removeFromCart(dish: Dish) {
  const quantity = (cart.value[dish.id] ?? 0) - 1
  if (quantity > 0) {
    cart.value[dish.id] = quantity
  } else {
    delete cart.value[dish.id]
  }
}

async function sendOrder() {
  sending.value = true
  orderError.value = ''
  try {
    placedOrder.value = await placeOrder(
      cartLines.value.map((line) => ({ dishId: line.dish.id, quantity: line.quantity })),
    )
    cart.value = {}
  } catch (error) {
    orderError.value = error instanceof Error ? error.message : 'The order could not be sent.'
  } finally {
    sending.value = false
  }
}

onMounted(async () => {
  try {
    dishes.value = await fetchDishes()
  } catch (error) {
    menuError.value = error instanceof Error ? error.message : 'The menu could not be loaded.'
  }
})
</script>

<template>
  <main>
    <h1>orderapp</h1>

    <nav class="views">
      <button type="button" :aria-pressed="!showKitchen" @click="showKitchen = false">Guest</button>
      <button type="button" :aria-pressed="showKitchen" @click="showKitchen = true">Kitchen</button>
    </nav>

    <KitchenView v-if="showKitchen" />

    <div v-else class="layout">
      <section>
        <h2>Menu</h2>
        <p v-if="menuError" class="error">{{ menuError }}</p>
        <ul class="dishes">
          <li v-for="dish in dishes" :key="dish.id">
            <span>{{ dish.name }}</span>
            <span class="price">{{ formatPrice(dish.priceCents) }}</span>
            <button type="button" @click="addToCart(dish)">Add</button>
          </li>
        </ul>
      </section>

      <section>
        <h2>Cart</h2>
        <p v-if="cartIsEmpty" class="muted">Your cart is empty.</p>
        <ul v-else class="cart">
          <li v-for="line in cartLines" :key="line.dish.id">
            <span>{{ line.quantity }} × {{ line.dish.name }}</span>
            <span class="price">{{ formatPrice(line.lineTotalCents) }}</span>
            <button type="button" aria-label="Remove one" @click="removeFromCart(line.dish)">−</button>
          </li>
        </ul>

        <p v-if="!cartIsEmpty" class="total">Total: {{ formatPrice(cartTotalCents) }}</p>

        <button type="button" :disabled="cartIsEmpty || sending" @click="sendOrder">
          {{ sending ? 'Sending…' : 'Send order' }}
        </button>
        <p v-if="orderError" class="error">{{ orderError }}</p>

        <div v-if="placedOrder" class="success">
          <p>Order #{{ placedOrder.id }} has been sent. Total: {{ formatPrice(placedOrder.totalCents) }}</p>
        </div>
      </section>
    </div>
  </main>
</template>

<style scoped>
.views {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1.5rem;
}

.views button[aria-pressed='true'] {
  font-weight: bold;
  text-decoration: underline;
}

.layout {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 2rem;
}

ul {
  list-style: none;
  padding: 0;
}

li {
  display: grid;
  grid-template-columns: 1fr auto auto;
  align-items: center;
  gap: 0.75rem;
  padding: 0.4rem 0;
  border-bottom: 1px solid #ddd;
}

.price,
.total {
  font-variant-numeric: tabular-nums;
}

.total {
  font-weight: bold;
}

.muted {
  color: #777;
}

.error {
  color: #b00020;
}

.success {
  color: #1b5e20;
}
</style>
