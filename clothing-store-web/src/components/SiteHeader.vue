<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()

const loginTarget = computed(() => ({
  name: 'login',
  query: { redirect: route.fullPath }
}))

async function handleLogout() {
  await auth.logout()
  router.push('/')
}
</script>

<template>
  <header class="header">
    <div class="promo">Sign up and get 20% off your first order. <a href="#">Sign Up Now</a></div>
    <div class="container header__main">
      <RouterLink to="/" class="logo">SHOP.CO</RouterLink>

      <nav class="nav" aria-label="Main">
        <RouterLink to="/category/casual">Shop</RouterLink>
        <RouterLink to="/category/casual">On Sale</RouterLink>
        <RouterLink to="/#new-arrivals">New Arrivals</RouterLink>
        <RouterLink to="/#brands">Brands</RouterLink>
      </nav>

      <div class="actions">
        <button class="icon-btn" aria-label="Search">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <circle cx="11" cy="11" r="7" stroke="currentColor" stroke-width="1.6" />
            <path d="m16.5 16.5 4 4" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" />
          </svg>
        </button>
        <RouterLink to="/cart" class="icon-btn" aria-label="Cart">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <path d="M3 4h2l2.4 11.2a2 2 0 0 0 2 1.6h7.9a2 2 0 0 0 2-1.6L20.5 8H6"
                  stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
            <circle cx="10" cy="20" r="1.2" fill="currentColor" />
            <circle cx="17" cy="20" r="1.2" fill="currentColor" />
          </svg>
          <span class="badge">2</span>
        </RouterLink>

        <div v-if="auth.user" class="account">
          <span class="account__name">Hi, {{ auth.user.nickname }}</span>
          <button class="account__logout" type="button" @click="handleLogout">Sign out</button>
        </div>
        <RouterLink v-else :to="loginTarget" class="account account--guest">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <circle cx="12" cy="8" r="3.4" stroke="currentColor" stroke-width="1.6" />
            <path d="M5 20c0-3.6 3.1-5.6 7-5.6s7 2 7 5.6" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" />
          </svg>
          Sign in
        </RouterLink>
      </div>
    </div>
  </header>
</template>

<style scoped>
.promo {
  background: var(--ink);
  color: #fff;
  font-size: 12px;
  text-align: center;
  padding: 9px 16px;
}

.promo a {
  text-decoration: underline;
  text-underline-offset: 2px;
}

.header__main {
  display: flex;
  align-items: center;
  gap: 32px;
  min-height: var(--header-height);
}

.logo {
  font-family: 'Archivo Black', sans-serif;
  font-size: 26px;
  letter-spacing: -0.5px;
  flex-shrink: 0;
}

.nav {
  display: flex;
  gap: 24px;
  font-size: 15px;
}

.nav a {
  position: relative;
}

.nav a:hover::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: -6px;
  height: 1px;
  background: var(--ink);
}

.actions {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-left: auto;
}

.icon-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  position: relative;
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 50%;
  background: transparent;
  cursor: pointer;
}

.icon-btn:hover {
  background: var(--surface-2);
}

.badge {
  position: absolute;
  top: 0;
  right: 0;
  min-width: 16px;
  height: 16px;
  padding: 0 4px;
  border-radius: 9px;
  background: var(--ink);
  color: #fff;
  font-size: 10px;
  line-height: 16px;
  text-align: center;
}

.account {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
}

.account--guest {
  padding: 8px 14px;
  border: 1px solid var(--line);
  border-radius: 62px;
}

.account__name {
  max-width: 180px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.account__logout {
  border: none;
  background: none;
  padding: 0;
  font-size: 12px;
  color: var(--muted);
  text-decoration: underline;
  cursor: pointer;
}

@media (max-width: 1024px) {
  .nav {
    display: none;
  }
}

@media (max-width: 640px) {
  .header__main {
    gap: 12px;
  }

  .promo {
    font-size: 11px;
  }

  .account__name {
    max-width: 90px;
  }
}
</style>
