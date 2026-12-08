<script setup lang="ts">
import { RouterLink } from 'vue-router'
import type { Product } from '@/data/products'
import StarRating from '@/components/StarRating.vue'

defineProps<{ product: Product }>()
</script>

<template>
  <RouterLink :to="`/product/${product.id}`" class="card">
    <div class="card__media">
      <img :src="product.image" :alt="product.name" loading="lazy" />
    </div>
    <h3 class="card__name">{{ product.name }}</h3>
    <StarRating :value="product.rating" />
    <div class="card__price">
      <span class="price">${{ product.price }}</span>
      <span v-if="product.compareAt" class="price price--compare">${{ product.compareAt }}</span>
      <span v-if="product.compareAt" class="card__discount">
        -{{ Math.round((1 - product.price / product.compareAt) * 100) }}%
      </span>
    </div>
  </RouterLink>
</template>

<style scoped>
.card {
  display: block;
}

.card__media {
  aspect-ratio: 1 / 1;
  border-radius: var(--radius-lg);
  background: var(--surface);
  overflow: hidden;
}

.card__media img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center 20%;
  transition: transform 0.4s ease;
}

.card:hover .card__media img {
  transform: scale(1.04);
}

.card__name {
  font-family: Inter, sans-serif;
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 0;
  text-transform: none;
  margin: 14px 0 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card__price {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 8px;
}

.card__discount {
  padding: 3px 8px;
  border-radius: 62px;
  background: rgba(255, 51, 51, 0.1);
  color: var(--danger);
  font-size: 12px;
  font-weight: 500;
}
</style>
