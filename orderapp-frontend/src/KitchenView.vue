<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'

interface KitchenItem {
  id: number
  name: string
  quantity: number
  done: boolean
}

interface KitchenOrder {
  id: number
  placedAt: string
  items: KitchenItem[]
}

// The kitchen screen refreshes regularly so that new orders show up without a reload.
const REFRESH_MS = 5000

const orders = ref<KitchenOrder[]>([])
const loadError = ref('')
const updateError = ref('')
let timer: number | undefined

function formatTime(iso: string): string {
  return new Date(iso).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
}

async function loadOrders() {
  try {
    const response = await fetch('/api/kitchen/orders')
    if (!response.ok) throw new Error(`HTTP ${response.status}`)
    orders.value = await response.json()
    loadError.value = ''
  } catch {
    loadError.value = 'The open orders could not be loaded.'
  }
}

async function setItemDone(item: KitchenItem) {
  updateError.value = ''
  try {
    const response = await fetch(`/api/kitchen/items/${item.id}/done`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ done: !item.done }),
    })
    if (!response.ok) throw new Error(`HTTP ${response.status}`)
  } catch {
    updateError.value = 'The item could not be updated.'
  }
  // Reload either way, so the screen shows what the server actually stores.
  await loadOrders()
}

onMounted(() => {
  loadOrders()
  timer = window.setInterval(loadOrders, REFRESH_MS)
})

onUnmounted(() => {
  if (timer !== undefined) window.clearInterval(timer)
})
</script>

<template>
  <section>
    <h2>Open orders</h2>
    <p v-if="loadError" role="alert">{{ loadError }}</p>
    <p v-if="updateError" role="alert">{{ updateError }}</p>
    <p v-if="!loadError && orders.length === 0">No open orders.</p>
    <div class="orders">
      <article v-for="order in orders" :key="order.id" class="order">
        <header>
          <strong>Order #{{ order.id }}</strong>
          <span>{{ formatTime(order.placedAt) }}</span>
        </header>
        <ul>
          <li v-for="item in order.items" :key="item.id">
            <span :class="{ finished: item.done }">{{ item.quantity }} × {{ item.name }}</span>
            <button
              type="button"
              :aria-pressed="item.done"
              @click="setItemDone(item)"
            >
              {{ item.done ? 'Undo' : 'Done' }}
            </button>
          </li>
        </ul>
      </article>
    </div>
  </section>
</template>

<style scoped>
.orders {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
}

.order {
  border: 1px solid #ccc;
  border-radius: 8px;
  padding: 0.75rem 1rem;
  min-width: 16rem;
}

.order header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 0.5rem;
}

.order ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.order li {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
  padding: 0.25rem 0;
}

.finished {
  text-decoration: line-through;
  color: #888;
}
</style>
