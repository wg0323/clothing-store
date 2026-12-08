<script setup lang="ts">
import { computed, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { products } from '@/data/products'

interface CartItem {
  id: string
  name: string
  image: string
  price: number
  size: string
  color: string
  quantity: number
}

const items = ref<CartItem[]>([
  {
    id: products[0].id,
    name: products[0].name,
    image: products[0].image,
    price: products[0].price,
    size: 'Large',
    color: '#4F4631',
    quantity: 1
  },
  {
    id: products[2].id,
    name: products[2].name,
    image: products[2].image,
    price: products[2].price,
    size: 'Medium',
    color: '#1D1D1D',
    quantity: 2
  }
])

const subtotal = computed(() => items.value.reduce((sum, item) => sum + item.price * item.quantity, 0))
const discount = computed(() => Math.round(subtotal.value * 0.1))
const deliveryFee = 15
const total = computed(() => subtotal.value - discount.value + deliveryFee)

function remove(id: string) {
  items.value = items.value.filter((item) => item.id !== id)
}

function changeQuantity(item: CartItem, delta: number) {
  item.quantity = Math.max(1, item.quantity + delta)
}

function checkout() {
  alert('Static demo: checkout is not connected to a payment flow.')
}
</script>

<template>
  <div class="cart container">
    <nav class="breadcrumb" aria-label="Breadcrumb">
      <RouterLink to="/">Home</RouterLink>
      <span>/</span>
      <span>Cart</span>
    </nav>

    <h1 class="cart__title">Your cart</h1>

    <div v-if="items.length" class="cart__layout">
      <section class="cart__items">
        <article v-for="item in items" :key="item.id" class="item">
          <div class="item__media">
            <img :src="item.image" :alt="item.name" />
          </div>
          <div class="item__body">
            <div class="item__head">
              <h2>{{ item.name }}</h2>
              <button class="item__remove" type="button" aria-label="Remove" @click="remove(item.id)">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                  <path d="M6 6h12M9 6V4h6v2M8 6l1 14h6l1-14" stroke="currentColor" stroke-width="1.6"
                        stroke-linecap="round" stroke-linejoin="round" />
                </svg>
              </button>
            </div>
            <p class="item__meta">Size: <strong>{{ item.size }}</strong></p>
            <p class="item__meta">
              Color:
              <span class="dot" :style="{ background: item.color }" />
            </p>
            <div class="item__foot">
              <span class="price">${{ item.price }}</span>
              <div class="stepper">
                <button type="button" aria-label="Decrease" @click="changeQuantity(item, -1)">−</button>
                <span>{{ item.quantity }}</span>
                <button type="button" aria-label="Increase" @click="changeQuantity(item, 1)">+</button>
              </div>
            </div>
          </div>
        </article>
      </section>

      <aside class="summary">
        <h2>Order Summary</h2>
        <dl>
          <div>
            <dt>Subtotal</dt>
            <dd>${{ subtotal }}</dd>
          </div>
          <div>
            <dt>Discount (-10%)</dt>
            <dd class="summary__discount">-${{ discount }}</dd>
          </div>
          <div>
            <dt>Delivery Fee</dt>
            <dd>${{ deliveryFee }}</dd>
          </div>
          <div class="summary__total">
            <dt>Total</dt>
            <dd>${{ total }}</dd>
          </div>
        </dl>
        <form class="promo" @submit.prevent>
          <input type="text" placeholder="Add promo code" aria-label="Promo code" />
          <button type="submit">Apply</button>
        </form>
        <button class="btn btn--block" type="button" @click="checkout">
          Go to Checkout
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <path d="M5 12h14M13 6l6 6-6 6" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                  stroke-linejoin="round" />
          </svg>
        </button>
      </aside>
    </div>

    <div v-else class="cart__empty">
      <p>Your cart is empty.</p>
      <RouterLink to="/category/casual" class="btn">Continue shopping</RouterLink>
    </div>
  </div>
</template>

<style scoped>
.cart {
  padding-top: 28px;
  padding-bottom: 48px;
}

.breadcrumb {
  display: flex;
  gap: 8px;
  font-size: 13px;
  color: var(--muted);
  margin-bottom: 24px;
}

.cart__title {
  font-size: clamp(32px, 3.4vw, 44px);
  margin-bottom: 24px;
}

.cart__layout {
  display: grid;
  grid-template-columns: 1.5fr 0.9fr;
  gap: 24px;
  align-items: start;
}

.cart__items {
  display: grid;
  gap: 16px;
}

.item {
  display: grid;
  grid-template-columns: 124px 1fr;
  gap: 16px;
  padding: 16px;
  border: 1px solid var(--line);
  border-radius: var(--radius-lg);
}

.item__media {
  border-radius: 14px;
  background: var(--surface);
  overflow: hidden;
}

.item__media img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center 20%;
}

.item__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.item__head h2 {
  font-family: Inter, sans-serif;
  text-transform: none;
  letter-spacing: 0;
  font-size: 16px;
  font-weight: 700;
}

.item__remove {
  border: none;
  background: none;
  color: var(--danger);
  cursor: pointer;
}

.item__meta {
  margin-top: 6px;
  font-size: 13px;
  color: var(--muted);
}

.dot {
  display: inline-block;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  vertical-align: middle;
}

.item__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 14px;
}

.stepper {
  display: inline-flex;
  align-items: center;
  gap: 16px;
  padding: 6px 14px;
  border-radius: 62px;
  background: var(--surface-2);
}

.stepper button {
  border: none;
  background: none;
  font-size: 16px;
  cursor: pointer;
}

.summary {
  padding: 24px;
  border: 1px solid var(--line);
  border-radius: var(--radius-lg);
}

.summary h2 {
  font-family: Inter, sans-serif;
  text-transform: none;
  letter-spacing: 0;
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 18px;
}

.summary dl {
  margin: 0;
  display: grid;
  gap: 12px;
  font-size: 14px;
}

.summary dl > div {
  display: flex;
  justify-content: space-between;
}

.summary dt {
  color: var(--muted);
}

.summary dd {
  margin: 0;
  font-weight: 600;
}

.summary__discount {
  color: var(--danger);
}

.summary__total {
  padding-top: 14px;
  border-top: 1px solid var(--line);
  font-size: 16px;
}

.summary__total dt {
  color: var(--ink);
}

.summary__total dd {
  font-size: 22px;
}

.promo {
  display: flex;
  gap: 8px;
  margin: 20px 0;
}

.promo input {
  flex: 1;
  height: 44px;
  padding: 0 16px;
  border: none;
  border-radius: 62px;
  background: var(--surface-2);
  font: inherit;
  font-size: 13px;
  outline: none;
}

.promo button {
  height: 44px;
  padding: 0 20px;
  border: none;
  border-radius: 62px;
  background: var(--ink);
  color: #fff;
  font-size: 13px;
  cursor: pointer;
}

.cart__empty {
  padding: 64px 0;
  display: grid;
  gap: 20px;
  justify-items: start;
  color: var(--muted);
}

@media (max-width: 900px) {
  .cart__layout {
    grid-template-columns: 1fr;
  }
}
</style>
