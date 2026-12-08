<script setup lang="ts">
import { RouterLink } from 'vue-router'
import { newArrivals, topSelling } from '@/data/products'
import ProductCard from '@/components/ProductCard.vue'

const stats = [
  { value: '200+', label: 'International Brands' },
  { value: '2,000+', label: 'High-Quality Products' },
  { value: '30,000+', label: 'Happy Customers' }
]

const styles = [
  { name: 'Casual', image: '/images/product-tshirt.png' },
  { name: 'Formal', image: '/images/product-shirt.png' },
  { name: 'Party', image: '/images/product-striped.png' },
  { name: 'Gym', image: '/images/product-tshirt.png' }
]
</script>

<template>
  <div class="home">
    <section class="hero">
      <div class="container hero__grid">
        <div class="hero__copy">
          <h1 class="hero__title">Find clothes that matches your style</h1>
          <p class="hero__lead">
            Browse through our diverse range of meticulously crafted garments, designed to bring out
            your individuality and cater to your sense of style.
          </p>
          <RouterLink to="/category/casual" class="btn">Shop Now</RouterLink>
          <dl class="stats">
            <div v-for="stat in stats" :key="stat.label" class="stat">
              <dt class="stat__value">{{ stat.value }}</dt>
              <dd class="stat__label">{{ stat.label }}</dd>
            </div>
          </dl>
        </div>
        <div class="hero__media">
          <img src="/images/hero-desktop.png" alt="Model wearing a graphic t-shirt" />
        </div>
      </div>
    </section>

    <section id="brands" class="brands">
      <div class="container brands__row">
        <span class="brand brand--serif">VERSACE</span>
        <span class="brand">ZARA</span>
        <span class="brand brand--serif">GUCCI</span>
        <span class="brand brand--serif">PRADA</span>
        <span class="brand brand--script">Calvin Klein</span>
      </div>
    </section>

    <section id="new-arrivals" class="section">
      <div class="container">
        <h2 class="section__title">New Arrivals</h2>
        <div class="product-grid">
          <ProductCard v-for="product in newArrivals" :key="product.id" :product="product" />
        </div>
        <div class="section__more">
          <RouterLink to="/category/casual" class="btn btn--outline">View All</RouterLink>
        </div>
      </div>
    </section>

    <div class="container"><hr class="rule" /></div>

    <section class="section">
      <div class="container">
        <h2 class="section__title">Top Selling</h2>
        <div class="product-grid">
          <ProductCard v-for="product in topSelling" :key="product.id" :product="product" />
        </div>
        <div class="section__more">
          <RouterLink to="/category/casual" class="btn btn--outline">View All</RouterLink>
        </div>
      </div>
    </section>

    <section class="section">
      <div class="container">
        <div class="styles">
          <h2 class="styles__title">Browse by Dress Style</h2>
          <div class="styles__grid">
            <RouterLink
              v-for="style in styles"
              :key="style.name"
              :to="`/category/${style.name.toLowerCase()}`"
              class="style-tile"
            >
              <img :src="style.image" :alt="style.name" loading="lazy" />
              <span>{{ style.name }}</span>
            </RouterLink>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.hero {
  background: var(--surface-2);
}

.hero__grid {
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  align-items: stretch;
  gap: 24px;
}

.hero__copy {
  padding: 72px 0 56px;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.hero__title {
  font-size: clamp(40px, 5.2vw, 68px);
  max-width: 620px;
}

.hero__lead {
  margin: 24px 0 32px;
  max-width: 540px;
  color: var(--muted);
  font-size: 15px;
}

.stats {
  display: flex;
  flex-wrap: wrap;
  gap: 32px;
  margin: 48px 0 0;
}

.stat {
  min-width: 120px;
}

.stat__value {
  font-size: 32px;
  font-weight: 700;
  margin: 0;
}

.stat__label {
  margin: 4px 0 0;
  font-size: 13px;
  color: var(--muted);
}

.hero__media {
  position: relative;
  min-height: 520px;
  overflow: hidden;
  border-radius: 0 0 0 24px;
}

.hero__media img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center 18%;
}

.brands {
  background: var(--ink);
  color: #fff;
  padding: 44px 0;
  margin-top: 48px;
}

.brands__row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 24px;
}

.brand {
  font-size: 24px;
  font-weight: 700;
  letter-spacing: 0.04em;
}

.brand--serif {
  font-family: 'Times New Roman', serif;
  letter-spacing: 0.14em;
}

.brand--script {
  font-family: 'Times New Roman', serif;
  font-style: italic;
  letter-spacing: 0.02em;
  text-transform: none;
}

.section__more {
  display: flex;
  justify-content: center;
  margin-top: 36px;
}

.rule {
  border: none;
  border-top: 1px solid var(--line);
  margin: 0;
}

.styles {
  padding: 24px;
  border-radius: 40px;
  background: var(--surface);
}

.styles__title {
  font-size: clamp(28px, 3vw, 40px);
  text-align: center;
  margin-bottom: 28px;
}

.styles__grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.style-tile {
  position: relative;
  height: 240px;
  border-radius: var(--radius-lg);
  overflow: hidden;
  background: #fff;
}

.style-tile img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center 20%;
}

.style-tile span {
  position: absolute;
  top: 16px;
  left: 16px;
  padding: 4px 12px;
  border-radius: 62px;
  background: rgba(255, 255, 255, 0.9);
  font-size: 14px;
  font-weight: 500;
}

@media (max-width: 1024px) {
  .hero__grid {
    grid-template-columns: 1fr;
  }

  .hero__copy {
    padding: 48px 0 0;
  }

  .hero__media {
    min-height: 420px;
    border-radius: 24px;
    margin-bottom: 24px;
  }

  .styles__grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .hero__title {
    font-size: 40px;
  }

  .stats {
    gap: 20px;
  }

  .stat__value {
    font-size: 24px;
  }

  .brands {
    margin-top: 32px;
  }

  .brand {
    font-size: 18px;
  }

  .style-tile {
    height: 160px;
  }
}
</style>
