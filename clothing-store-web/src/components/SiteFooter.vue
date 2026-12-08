<script setup lang="ts">
import { ref } from 'vue'

const email = ref('')
const subscribed = ref(false)

function subscribe() {
  if (!email.value) {
    return
  }
  subscribed.value = true
  email.value = ''
}
</script>

<template>
  <footer class="footer">
    <div class="container">
      <section class="newsletter">
        <h2 class="newsletter__title">Stay up to date about our latest offers</h2>
        <form class="newsletter__form" @submit.prevent="subscribe">
          <label class="newsletter__field">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" aria-hidden="true">
              <rect x="3" y="5" width="18" height="14" rx="2" stroke="currentColor" stroke-width="1.6" />
              <path d="m4 7 8 6 8-6" stroke="currentColor" stroke-width="1.6" />
            </svg>
            <input v-model="email" type="email" placeholder="Enter your email address" aria-label="Email address" />
          </label>
          <button class="newsletter__button" type="submit">
            {{ subscribed ? 'Subscribed' : 'Subscribe to Newsletter' }}
          </button>
        </form>
      </section>

      <div class="footer__columns">
        <div class="footer__brand">
          <RouterLink to="/" class="footer__logo">SHOP.CO</RouterLink>
          <p class="footer__about">
            We have clothes that suit your style and which you're proud to wear. From women to men.
          </p>
        </div>
        <div class="footer__col">
          <h3>Company</h3>
          <a href="#">About</a>
          <a href="#">Features</a>
          <a href="#">Works</a>
          <a href="#">Career</a>
        </div>
        <div class="footer__col">
          <h3>Help</h3>
          <a href="#">Customer Support</a>
          <a href="#">Delivery Details</a>
          <a href="#">Terms &amp; Conditions</a>
          <a href="#">Privacy Policy</a>
        </div>
        <div class="footer__col">
          <h3>FAQ</h3>
          <a href="#">Account</a>
          <a href="#">Manage Deliveries</a>
          <a href="#">Orders</a>
          <a href="#">Payments</a>
        </div>
        <div class="footer__col">
          <h3>Resources</h3>
          <a href="#">Free eBooks</a>
          <a href="#">Development Tutorial</a>
          <a href="#">How to — Blog</a>
          <a href="#">YouTube Playlist</a>
        </div>
      </div>

      <div class="footer__bottom">
        <p class="muted">Shop.co © 2000-2023, All Rights Reserved</p>
        <div class="payments" aria-label="Payment methods">
          <span>VISA</span><span>Mastercard</span><span>PayPal</span><span>Apple Pay</span><span>G Pay</span>
        </div>
      </div>
    </div>
  </footer>
</template>

<style scoped>
.footer {
  margin-top: 80px;
  background: var(--surface);
  padding-bottom: 40px;
}

.newsletter {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 32px;
  padding: 36px 64px;
  border-radius: var(--radius-lg);
  background: var(--ink);
  color: #fff;
  transform: translateY(-60px);
}

.newsletter__title {
  font-size: clamp(24px, 3vw, 40px);
  max-width: 560px;
}

.newsletter__form {
  display: grid;
  gap: 12px;
  width: min(360px, 100%);
}

.newsletter__field {
  display: flex;
  align-items: center;
  gap: 10px;
  height: 48px;
  padding: 0 16px;
  border-radius: 62px;
  background: #fff;
  color: var(--muted);
}

.newsletter__field input {
  flex: 1;
  border: none;
  outline: none;
  font: inherit;
  color: var(--ink);
  background: transparent;
}

.newsletter__button {
  height: 48px;
  border: none;
  border-radius: 62px;
  background: #fff;
  color: var(--ink);
  font-weight: 500;
  cursor: pointer;
}

.footer__columns {
  display: grid;
  grid-template-columns: 1.6fr repeat(4, 1fr);
  gap: 24px;
  padding-bottom: 40px;
}

.footer__logo {
  font-family: 'Archivo Black', sans-serif;
  font-size: 28px;
}

.footer__about {
  margin-top: 16px;
  max-width: 260px;
  font-size: 14px;
  color: var(--muted);
}

.footer__col {
  display: flex;
  flex-direction: column;
  gap: 12px;
  font-size: 14px;
  color: var(--muted);
}

.footer__col h3 {
  font-family: Inter, sans-serif;
  font-size: 14px;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  color: var(--ink);
  margin-bottom: 4px;
}

.footer__col a:hover {
  color: var(--ink);
}

.footer__bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding-top: 24px;
  border-top: 1px solid var(--line);
  font-size: 13px;
}

.payments {
  display: flex;
  gap: 8px;
}

.payments span {
  padding: 4px 8px;
  border: 1px solid var(--line);
  border-radius: 4px;
  background: #fff;
  font-size: 10px;
  color: var(--muted);
}

@media (max-width: 900px) {
  .newsletter {
    flex-direction: column;
    align-items: stretch;
    padding: 28px;
  }

  .newsletter__form {
    width: 100%;
  }

  .footer__columns {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .footer__columns {
    grid-template-columns: 1fr;
  }

  .footer__bottom {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
