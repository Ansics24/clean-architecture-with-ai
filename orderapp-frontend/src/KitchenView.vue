<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import { fetchOpenOrders, markItemDone, type Order, type OrderItem } from './api'

// The kitchen screen reloads the open orders regularly so new orders show up without a manual refresh.
const REFRESH_INTERVAL_MS = 5000

const orders = ref<Order[]>([])
const error = ref('')
let refreshTimer: number | undefined

async function loadOpenOrders() {
  try {
    orders.value = await fetchOpenOrders()
    error.value = ''
  } catch (err) {
    error.value = err instanceof Error ? err.message : 'The open orders could not be loaded.'
  }
}

async function markDone(order: Order, item: OrderItem) {
  error.value = ''
  try {
    await markItemDone(order.id, item.id)
    await loadOpenOrders()
  } catch (err) {
    error.value = err instanceof Error ? err.message : 'The item could not be marked as done.'
  }
}

onMounted(() => {
  loadOpenOrders()
  refreshTimer = window.setInterval(loadOpenOrders, REFRESH_INTERVAL_MS)
})

onUnmounted(() => {
  window.clearInterval(refreshTimer)
})
</script>

<template>
  <section>
    <h2>Open orders</h2>
    <p v-if="error" class="error">{{ error }}</p>
    <p v-if="orders.length === 0 && !error" class="muted">No open orders.</p>

    <div class="orders">
      <article v-for="order in orders" :key="order.id" class="order">
        <h3>Order #{{ order.id }}</h3>
        <ul>
          <li v-for="item in order.items" :key="item.id" :class="{ done: item.done }">
            <span>{{ item.quantity }} × {{ item.dishName }}</span>
            <button v-if="!item.done" type="button" @click="markDone(order, item)">Mark done</button>
            <span v-else class="muted">Done ✓</span>
          </li>
        </ul>
      </article>
    </div>
  </section>
</template>

<style scoped>
.orders {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 1rem;
}

.order {
  border: 1px solid #ddd;
  border-radius: 6px;
  padding: 0.75rem 1rem;
}

.order h3 {
  margin: 0 0 0.5rem;
}

ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

li {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 0.75rem;
  padding: 0.35rem 0;
  border-bottom: 1px solid #eee;
}

li.done span:first-child {
  text-decoration: line-through;
  color: #777;
}

.muted {
  color: #777;
}

.error {
  color: #b00020;
}
</style>
