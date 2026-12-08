<script setup lang="ts">
import { computed, ref } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import { products } from '@/data/products'
import ProductCard from '@/components/ProductCard.vue'

const route = useRoute()
const selectedSize = ref('Large')

const slug = computed(() => String(route.params.slug ?? 'casual'))
const title = computed(() => {
  const value = slug.value.replace(/-/g, ' ')
  return value.charAt(0).toUpperCase() + value.slice(1)
})

const colors = ['#4F4631', '#314F4A', '#31344F', '#F0EEED', '#CC2222']
const sizes = ['XX-Small', 'X-Small', 'Small', 'Medium', 'Large', 'X-Large', 'XX-Large']
const styleFilters = ['Casual', 'Formal', 'Party', 'Gym']
</script>

<template>
  <div class="category container">
    <nav class="breadcrumb" aria-label="Breadcrumb">
      <RouterLink to="/">Home</RouterLink>
      <span>/</span>
      <span>{{ title }}</span>
    </nav>

    <header class="category__head">
      <h1>{{ title }}</h1>
      <p class="muted">Showing 1-{{ products.length }} of {{ products.length }} products</p>
    </header>

    <div class="category__layout">
      <aside class="filters">
        <div class="filters__group">
          <h2>Colors</h2>
          <div class="swatches">
            <button
              v-for="color in colors"
              :key="color"
              class="swatch"
              :style="{ background: color }"
              :aria-label="`Color ${color}`"
              type="button"
            />
          </div>
        </div>

        <div class="filters__group">
          <h2>Sizes</h2>
          <div class="sizes">
            <button
              v-for="size in sizes"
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

        <div class="filters__group">
          <h2>Dress Style</h2>
          <ul class="styles">
            <li v-for="style in styleFilters" :key="style">
              <RouterLink :to="`/category/${style.toLowerCase()}`">{{ style }}</RouterLink>
            </li>
          </ul>
        </div>

        <button class="btn btn--block" type="button">Apply Filter</button>
      </aside>

      <section class="results">
        <div class="results__bar">
          <span class="muted">{{ products.length }} products</span>
          <label class="sort">
            Sort by:
            <select>
              <option>Most Popular</option>
              <option>Price: Low to High</option>
              <option>Price: High to Low</option>
            </select>
          </label>
        </div>
        <div class="product-grid">
          <ProductCard v-for="product in products" :key="product.id" :product="product" />
        </div>
        <div class="pagination">
          <button type="button" disabled>Previous</button>
          <button type="button" class="pagination__page pagination__page--active">1</button>
          <button type="button" class="pagination__page">2</button>
          <button type="button" class="pagination__page">3</button>
          <button type="button">Next</button>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.category {
  padding-top: 28px;
}

.breadcrumb {
  display: flex;
  gap: 8px;
  font-size: 13px;
  color: var(--muted);
  margin-bottom: 24px;
}

.category__head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 24px;
}

.category__head h1 {
  font-size: clamp(32px, 3.4vw, 44px);
}

.category__head p {
  font-size: 13px;
}

.category__layout {
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 32px;
  padding-bottom: 48px;
}

.filters {
  padding: 24px;
  border: 1px solid var(--line);
  border-radius: var(--radius-lg);
  height: fit-content;
}

.filters__group {
  padding-bottom: 20px;
  margin-bottom: 20px;
  border-bottom: 1px solid var(--line);
}

.filters__group h2 {
  font-family: Inter, sans-serif;
  font-size: 14px;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.06em;
  margin-bottom: 14px;
}

.swatches {
  display: flex;
  gap: 10px;
}

.swatch {
  width: 28px;
  height: 28px;
  border: 1px solid var(--line);
  border-radius: 50%;
  cursor: pointer;
}

.sizes {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.size {
  padding: 8px 14px;
  border: 1px solid var(--line);
  border-radius: 62px;
  background: var(--surface-2);
  font-size: 12px;
  cursor: pointer;
}

.size--active {
  background: var(--ink);
  color: #fff;
  border-color: var(--ink);
}

.styles {
  list-style: none;
  margin: 0;
  padding: 0;
  display: grid;
  gap: 10px;
  font-size: 14px;
  color: var(--muted);
}

.results__bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  font-size: 14px;
}

.sort {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: var(--muted);
  font-size: 13px;
}

.sort select {
  border: none;
  background: transparent;
  font: inherit;
  color: var(--ink);
  font-weight: 500;
}

.pagination {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: 32px;
  padding-top: 20px;
  border-top: 1px solid var(--line);
}

.pagination button {
  border: none;
  background: none;
  font-size: 13px;
  color: var(--muted);
  cursor: pointer;
}

.pagination button:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.pagination__page--active {
  font-weight: 700;
  color: var(--ink) !important;
}

@media (max-width: 900px) {
  .category__layout {
    grid-template-columns: 1fr;
  }

  .filters {
    display: none;
  }
}
</style>
