<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import { fetchOpenOrders, markItemDone, type KitchenOrder } from './api'

const orders = ref<KitchenOrder[]>([])
const error = ref('')
let timer: number | undefined

async function load() {
  try {
    orders.value = await fetchOpenOrders()
    error.value = ''
  } catch (e) {
    error.value = e instanceof Error ? e.message : 'Could not load the open orders'
  }
}

async function done(orderId: number, dishId: number) {
  try {
    await markItemDone(orderId, dishId)
    await load()
  } catch (e) {
    error.value = e instanceof Error ? e.message : 'Could not mark the item as done'
  }
}

const time = (iso: string) => new Date(iso).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })

onMounted(() => {
  load()
  timer = window.setInterval(load, 5000)
})
onUnmounted(() => window.clearInterval(timer))
</script>

<template>
  <section class="kitchen">
    <h2>Open orders</h2>
    <p v-if="error" class="error" role="alert">{{ error }}</p>
    <p v-if="!orders.length && !error">No open orders.</p>
    <article v-for="o in orders" :key="o.id" class="order">
      <h3>Order #{{ o.id }} <small>{{ time(o.placedAt) }}</small></h3>
      <ul>
        <li v-for="i in o.items" :key="i.dishId" :class="{ done: i.done }">
          <span>{{ i.quantity }}× {{ i.dishName }}</span>
          <span v-if="i.done">Done</span>
          <button v-else @click="done(o.id, i.dishId)">Mark as done</button>
        </li>
      </ul>
    </article>
  </section>
</template>

<style scoped>
.order { border: 1px solid #ccc; border-radius: 0.5rem; padding: 0.5rem 1rem; margin-bottom: 1rem; }
.order h3 { margin: 0.25rem 0; }
.order small { font-weight: normal; opacity: 0.7; }
ul { list-style: none; padding: 0; margin: 0; }
li { display: flex; justify-content: space-between; align-items: center; gap: 1rem; padding: 0.35rem 0; }
li.done { opacity: 0.5; text-decoration: line-through; }
.error { color: #b00020; }
</style>
