<script setup lang="ts">
import { computed, ref } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import { findProduct, products } from '@/data/products'
import StarRating from '@/components/StarRating.vue'
import ProductCard from '@/components/ProductCard.vue'

const route = useRoute()
const product = computed(() => findProduct(String(route.params.id)))

const activeImage = ref(product.value?.image ?? '')
const selectedColor = ref(0)
const selectedSize = ref('Large')
const quantity = ref(1)
const activeTab = ref<'details' | 'reviews' | 'faqs'>('details')
const notice = ref('')

const tabs = [
  { key: 'details' as const, label: 'Product Details' },
  { key: 'reviews' as const, label: 'Rating & Reviews' },
  { key: 'faqs' as const, label: 'FAQs' }
]

const gallery = computed(() => {
  if (!product.value) {
    return []
  }
  return [product.value.image, '/images/product-shirt.png', '/images/product-striped.png']
})

const related = computed(() =>
  products.filter((item) => item.id !== product.value?.id).slice(0, 4)
)

function addToCart() {
  notice.value = 'This page is a static demo, the cart is not connected.'
  window.setTimeout(() => {
    notice.value = ''
  }, 2400)
}
</script>

<template>
  <div v-if="product" class="detail container">
    <nav class="breadcrumb" aria-label="Breadcrumb">
      <RouterLink to="/">Home</RouterLink>
      <span>/</span>
      <RouterLink to="/category/casual">Casual</RouterLink>
      <span>/</span>
      <span>{{ product.name }}</span>
    </nav>

    <div class="detail__grid">
      <div class="gallery">
        <div class="gallery__thumbs">
          <button
            v-for="image in gallery"
            :key="image"
            type="button"
            class="gallery__thumb"
            :class="{ 'gallery__thumb--active': activeImage === image }"
            @click="activeImage = image"
          >
            <img :src="image" alt="" />
          </button>
        </div>
        <div class="gallery__main">
          <img :src="activeImage" :alt="product.name" />
        </div>
      </div>

      <div class="info">
        <h1 class="info__title">{{ product.name }}</h1>
        <div class="info__rating">
          <StarRating :value="product.rating" />
          <span class="muted">{{ product.rating }}/5</span>
        </div>
        <div class="info__price">
          <span class="price">${{ product.price }}</span>
          <span v-if="product.compareAt" class="price price--compare">${{ product.compareAt }}</span>
          <span v-if="product.compareAt" class="info__discount">
            -{{ Math.round((1 - product.price / product.compareAt) * 100) }}%
          </span>
        </div>
        <p class="info__desc">{{ product.description }}</p>

        <div class="info__block">
          <span class="overline">Select Colors</span>
          <div class="colors">
            <button
              v-for="(color, index) in product.colors"
              :key="color"
              type="button"
              class="color"
              :style="{ background: color }"
              :class="{ 'color--active': selectedColor === index }"
              @click="selectedColor = index"
            />
          </div>
        </div>

        <div class="info__block">
          <span class="overline">Choose Size</span>
          <div class="sizes">
            <button
              v-for="size in product.sizes"
              :key="size"
              type="button"
              class="size"
              :class="{ 'size--active': selectedSize === size }"
              @click="selectedSize = size"
            >
              {{ size }}
            </button>
          </div>
        </div>

        <div class="info__actions">
          <div class="stepper">
            <button type="button" aria-label="Decrease" @click="quantity = Math.max(1, quantity - 1)">−</button>
            <span>{{ quantity }}</span>
            <button type="button" aria-label="Increase" @click="quantity++">+</button>
          </div>
          <button class="btn btn--block" type="button" @click="addToCart">Add to Cart</button>
        </div>
        <p v-if="notice" class="notice">{{ notice }}</p>
      </div>
    </div>

    <div class="tabs">
      <div class="tabs__nav">
        <button
          v-for="tab in tabs"
          :key="tab.key"
          type="button"
          :class="{ 'tabs__button--active': activeTab === tab.key }"
          @click="activeTab = tab.key"
        >
          {{ tab.label }}
        </button>
      </div>

      <div v-if="activeTab === 'details'" class="tabs__body">
        <p>{{ product.description }}</p>
        <ul>
          <li>Composition: 100% cotton, mid-weight jersey.</li>
          <li>Care: machine wash cold, do not tumble dry.</li>
          <li>Fit: regular, true to size.</li>
        </ul>
      </div>
      <div v-else-if="activeTab === 'reviews'" class="tabs__body">
        <p class="muted">Static review section for the QR login demo.</p>
        <div class="review">
          <StarRating :value="5" />
          <strong>Samantha D.</strong>
          <p>"The fabric is soft and the print looks even better in person."</p>
        </div>
      </div>
      <div v-else class="tabs__body">
        <p><strong>Can I return it?</strong> Yes, within 30 days of delivery.</p>
        <p><strong>How long is shipping?</strong> 3-5 business days.</p>
      </div>
    </div>

    <section class="related">
      <h2 class="section__title">You might also like</h2>
      <div class="product-grid">
        <ProductCard v-for="item in related" :key="item.id" :product="item" />
      </div>
    </section>
  </div>

  <div v-else class="container not-found">
    <h1>Product not found</h1>
    <RouterLink to="/" class="btn">Back to home</RouterLink>
  </div>
</template>

<style scoped>
.detail {
  padding-top: 28px;
}

.breadcrumb {
  display: flex;
  gap: 8px;
  font-size: 13px;
  color: var(--muted);
  margin-bottom: 24px;
}

.detail__grid {
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
  gap: 48px;
}

.gallery {
  display: grid;
  grid-template-columns: 100px 1fr;
  gap: 14px;
}

.gallery__thumbs {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.gallery__thumb {
  padding: 0;
  border: 1px solid transparent;
  border-radius: var(--radius-lg);
  overflow: hidden;
  cursor: pointer;
  background: var(--surface);
}

.gallery__thumb--active {
  border-color: var(--ink);
}

.gallery__thumb img {
  width: 100%;
  aspect-ratio: 1 / 1;
  object-fit: cover;
  object-position: center 20%;
}

.gallery__main {
  border-radius: var(--radius-lg);
  background: var(--surface);
  overflow: hidden;
}

.gallery__main img {
  width: 100%;
  height: 100%;
  min-height: 520px;
  object-fit: cover;
  object-position: center 20%;
}

.info__title {
  font-size: clamp(30px, 3vw, 40px);
  margin-bottom: 12px;
}

.info__rating {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  margin-bottom: 16px;
}

.info__price {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--line);
}

.info__price .price {
  font-size: 30px;
}

.info__discount {
  padding: 4px 10px;
  border-radius: 62px;
  background: rgba(255, 51, 51, 0.1);
  color: var(--danger);
  font-size: 13px;
}

.info__desc {
  margin: 18px 0;
  color: var(--muted);
  font-size: 14px;
}

.info__block {
  padding: 18px 0;
  border-top: 1px solid var(--line);
}

.colors {
  display: flex;
  gap: 12px;
  margin-top: 12px;
}

.color {
  width: 34px;
  height: 34px;
  border: 1px solid var(--line);
  border-radius: 50%;
  cursor: pointer;
}

.color--active {
  outline: 2px solid var(--ink);
  outline-offset: 2px;
}

.sizes {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 12px;
}

.size {
  padding: 10px 20px;
  border: none;
  border-radius: 62px;
  background: var(--surface-2);
  font-size: 13px;
  cursor: pointer;
}

.size--active {
  background: var(--ink);
  color: #fff;
}

.info__actions {
  display: flex;
  gap: 12px;
  margin-top: 20px;
}

.stepper {
  display: inline-flex;
  align-items: center;
  gap: 18px;
  height: 52px;
  padding: 0 18px;
  border-radius: 62px;
  background: var(--surface-2);
}

.stepper button {
  border: none;
  background: none;
  font-size: 18px;
  cursor: pointer;
}

.notice {
  margin-top: 12px;
  font-size: 13px;
  color: var(--muted);
}

.tabs {
  margin-top: 64px;
}

.tabs__nav {
  display: flex;
  justify-content: space-between;
  border-bottom: 1px solid var(--line);
  font-size: 15px;
}

.tabs__nav button {
  flex: 1;
  padding: 16px 0;
  border: none;
  background: none;
  color: var(--muted);
  cursor: pointer;
}

.tabs__button--active {
  color: var(--ink) !important;
  border-bottom: 2px solid var(--ink);
  font-weight: 500;
}

.tabs__body {
  padding: 28px 0;
  color: var(--muted);
  font-size: 14px;
}

.tabs__body ul {
  padding-left: 18px;
  line-height: 2;
}

.review {
  margin-top: 16px;
  max-width: 520px;
  padding: 20px;
  border: 1px solid var(--line);
  border-radius: var(--radius-lg);
}

.review p {
  margin-top: 8px;
}

.related {
  padding: 48px 0 24px;
}

.not-found {
  padding: 96px 0;
  display: grid;
  gap: 24px;
  justify-items: start;
}

@media (max-width: 900px) {
  .detail__grid {
    grid-template-columns: 1fr;
    gap: 24px;
  }

  .gallery {
    grid-template-columns: 1fr;
  }

  .gallery__thumbs {
    flex-direction: row;
  }

  .gallery__thumb {
    width: 88px;
  }

  .gallery__main img {
    min-height: 380px;
  }
}
</style>
