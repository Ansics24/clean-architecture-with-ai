<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import Kitchen from './Kitchen.vue'
import { fetchDishes, formatPrice, payBill, sendOrder, type Dish, type Payment, type PlacedOrder } from './api'

const view = ref<'guest' | 'kitchen'>('guest')
const dishes = ref<Dish[]>([])
const cart = ref<Map<number, number>>(new Map())
const error = ref('')
const sending = ref(false)
const confirmation = ref<PlacedOrder | null>(null)
const payment = ref<Payment | null>(null)
const paying = ref(false)

const categories = computed(() => {
  const groups = new Map<string, Dish[]>()
  for (const d of dishes.value) groups.set(d.category, [...(groups.get(d.category) ?? []), d])
  return [...groups.entries()]
})

const cartLines = computed(() =>
  dishes.value
    .filter((d) => cart.value.has(d.id))
    .map((d) => ({ dish: d, quantity: cart.value.get(d.id)! })),
)
const total = computed(() => cartLines.value.reduce((s, l) => s + l.dish.priceCents * l.quantity, 0))

function setQuantity(id: number, quantity: number) {
  const next = new Map(cart.value)
  if (quantity <= 0) next.delete(id)
  else next.set(id, quantity)
  cart.value = next
}
const add = (d: Dish) => setQuantity(d.id, (cart.value.get(d.id) ?? 0) + 1)

async function send() {
  error.value = ''
  sending.value = true
  try {
    confirmation.value = await sendOrder(
      cartLines.value.map((l) => ({ dishId: l.dish.id, quantity: l.quantity })),
    )
    payment.value = null
    cart.value = new Map()
  } catch (e) {
    error.value = e instanceof Error ? e.message : 'Could not send the order'
  } finally {
    sending.value = false
  }
}

async function pay() {
  if (!confirmation.value) return
  error.value = ''
  paying.value = true
  try {
    payment.value = await payBill(confirmation.value.id)
  } catch (e) {
    error.value = e instanceof Error ? e.message : 'Could not pay the bill'
  } finally {
    paying.value = false
  }
}

onMounted(async () => {
  try {
    dishes.value = await fetchDishes()
  } catch (e) {
    error.value = e instanceof Error ? e.message : 'Could not load the menu'
  }
})
</script>

<template>
  <main>
    <h1>orderapp</h1>
    <nav class="views">
      <button :disabled="view === 'guest'" @click="view = 'guest'">Order</button>
      <button :disabled="view === 'kitchen'" @click="view = 'kitchen'">Kitchen</button>
    </nav>
    <Kitchen v-if="view === 'kitchen'" />
    <template v-else>
    <p v-if="error" class="error" role="alert">{{ error }}</p>

    <section v-if="confirmation" class="confirmation">
      <h2>Thank you! Order #{{ confirmation.id }} was sent.</h2>
      <p>Total: {{ formatPrice(confirmation.totalCents) }}</p>
      <p v-if="payment">Paid — thank you! Payment reference: {{ payment.reference }}</p>
      <button v-else :disabled="paying" @click="pay">
        {{ paying ? 'Paying…' : `Pay ${formatPrice(confirmation.totalCents)}` }}
      </button>
      <button @click="confirmation = null">Order more</button>
    </section>

    <div v-else class="layout">
      <section class="menu">
        <h2>Menu</h2>
        <div v-for="[category, items] in categories" :key="category">
          <h3>{{ category }}</h3>
          <ul>
            <li v-for="d in items" :key="d.id">
              <span>{{ d.name }}</span>
              <span>{{ formatPrice(d.priceCents) }}</span>
              <button @click="add(d)">Add</button>
            </li>
          </ul>
        </div>
      </section>

      <aside class="cart">
        <h2>Your cart</h2>
        <p v-if="!cartLines.length">The cart is empty.</p>
        <ul v-else>
          <li v-for="l in cartLines" :key="l.dish.id">
            <span>{{ l.dish.name }}</span>
            <span class="qty">
              <button :aria-label="`Remove one ${l.dish.name}`" @click="setQuantity(l.dish.id, l.quantity - 1)">−</button>
              {{ l.quantity }}
              <button :aria-label="`Add one ${l.dish.name}`" @click="setQuantity(l.dish.id, l.quantity + 1)">+</button>
            </span>
            <span>{{ formatPrice(l.dish.priceCents * l.quantity) }}</span>
          </li>
        </ul>
        <p class="total"><strong>Total: {{ formatPrice(total) }}</strong></p>
        <button :disabled="!cartLines.length || sending" @click="send">
          {{ sending ? 'Sending…' : 'Send order' }}
        </button>
      </aside>
    </div>
    </template>
  </main>
</template>

<style scoped>
main { max-width: 56rem; margin: 0 auto; padding: 1rem; text-align: left; }
.views { display: flex; gap: 0.5rem; margin-bottom: 1rem; }
.layout { display: grid; grid-template-columns: 1fr 1fr; gap: 2rem; }
@media (max-width: 40rem) { .layout { grid-template-columns: 1fr; } }
ul { list-style: none; padding: 0; margin: 0; }
li { display: flex; justify-content: space-between; align-items: center; gap: 1rem; padding: 0.35rem 0; }
li > span:first-child { flex: 1; }
.qty { display: inline-flex; gap: 0.5rem; align-items: center; }
.error { color: #b00020; }
.total { text-align: right; }
</style>
