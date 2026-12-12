<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import * as QRCode from 'qrcode'
import {
  createQrSession,
  exchangeQrSession,
  getQrStatus,
  type QrStatusCode
} from '@/api/auth'
import { useAuthStore } from '@/stores/auth'

type Phase = 'loading' | QrStatusCode | 'EXPIRED' | 'ERROR'

interface StoredSession {
  ticket: string
  secret: string
  qrContent: string
  expiresAt: number
  pollIntervalMs: number
}

const STORAGE_KEY = 'cs-qr-session'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()

const phase = ref<Phase>('loading')
const session = ref<StoredSession | null>(null)
const scannedDevice = ref('')
const nickname = ref('')
const remaining = ref(0)
const totalSeconds = ref(0)
const errorMessage = ref('')
const exchanging = ref(false)
const scannerMode = ref(false)
const canvas = ref<HTMLCanvasElement | null>(null)

let pollTimer: number | undefined
let tickTimer: number | undefined
let redirectTimer: number | undefined
let consecutiveFailures = 0

const countdown = computed(() => {
  const seconds = Math.max(0, remaining.value)
  return `${Math.floor(seconds / 60)}:${String(seconds % 60).padStart(2, '0')}`
})

const progress = computed(() => {
  if (totalSeconds.value <= 0) {
    return 0
  }
  return Math.max(0, Math.min(100, (remaining.value / totalSeconds.value) * 100))
})

const canRefresh = computed(() => ['EXPIRED', 'CANCELED', 'ERROR'].includes(phase.value))

const statusText = computed(() => {
  switch (phase.value) {
    case 'loading':
      return '正在生成登录二维码'
    case 'WAITING':
      return '等待扫码'
    case 'SCANNED':
      return `已由 ${scannedDevice.value || '你的手机'} 扫描，请在手机上确认。`
    case 'CONFIRMED':
      return `欢迎回来，${nickname.value}`
    case 'CANCELED':
      return '已在手机上取消登录。'
    case 'EXPIRED':
      return '二维码已过期。'
    case 'ERROR':
      return errorMessage.value
    default:
      return ''
  }
})

function statusOf(error: unknown): number | undefined {
  if (typeof error === 'object' && error !== null && 'response' in error) {
    const response = (error as { response?: { status?: number } }).response
    return response?.status
  }
  return undefined
}

function redirectTarget(): string {
  const value = route.query.redirect
  if (typeof value === 'string' && value.startsWith('/') && !value.startsWith('//')) {
    return value
  }
  return '/'
}

async function renderQr(content: string) {
  if (!canvas.value) {
    return
  }
  await QRCode.toCanvas(canvas.value, content, {
    width: 208,
    margin: 1,
    color: { dark: '#000000', light: '#ffffff' }
  })
}

function clearStored() {
  sessionStorage.removeItem(STORAGE_KEY)
}

function restore(): StoredSession | null {
  const raw = sessionStorage.getItem(STORAGE_KEY)
  if (!raw) {
    return null
  }
  try {
    const parsed = JSON.parse(raw) as StoredSession
    if (!parsed.ticket || !parsed.secret || !parsed.expiresAt || parsed.expiresAt <= Date.now() + 1000) {
      return null
    }
    return parsed
  } catch {
    return null
  }
}

function startTick() {
  if (tickTimer) {
    clearInterval(tickTimer)
  }
  tickTimer = window.setInterval(() => {
    if (!session.value) {
      return
    }
    remaining.value = Math.max(0, Math.ceil((session.value.expiresAt - Date.now()) / 1000))
    if (remaining.value === 0 && phase.value === 'WAITING') {
      phase.value = 'EXPIRED'
      clearStored()
      clearTimeout(pollTimer)
    }
  }, 1000)
}

function schedulePoll(delay?: number) {
  clearTimeout(pollTimer)
  if (document.visibilityState === 'hidden') {
    return
  }
  if (!['WAITING', 'SCANNED'].includes(phase.value)) {
    return
  }
  pollTimer = window.setTimeout(poll, delay ?? session.value?.pollIntervalMs ?? 1200)
}

async function poll() {
  if (!session.value || exchanging.value) {
    return
  }
  try {
    const status = await getQrStatus(session.value.ticket, session.value.secret)
    consecutiveFailures = 0
    remaining.value = status.expiresIn
    if (status.status === 'SCANNED') {
      phase.value = 'SCANNED'
      scannedDevice.value = status.scannedDevice ?? ''
    } else if (status.status === 'CONFIRMED') {
      await finishLogin()
      return
    } else if (status.status === 'CANCELED') {
      phase.value = 'CANCELED'
      clearStored()
      return
    }
  } catch (error) {
    const status = statusOf(error)
    if (status === 404) {
      phase.value = 'EXPIRED'
      clearStored()
      return
    }
    if (status === 403) {
      phase.value = 'ERROR'
      errorMessage.value = '登录会话已失效，请刷新二维码。'
      clearStored()
      return
    }
    consecutiveFailures += 1
    if (consecutiveFailures >= 5) {
      phase.value = 'ERROR'
      errorMessage.value = '无法连接服务器，请检查后端后刷新二维码。'
      return
    }
  }
  schedulePoll()
}

async function finishLogin() {
  if (!session.value || exchanging.value) {
    return
  }
  exchanging.value = true
  try {
    const result = await exchangeQrSession(session.value.ticket, session.value.secret)
    auth.setSession(result.user, result.accessToken)
    nickname.value = result.user.nickname || result.user.username
    clearStored()
    phase.value = 'CONFIRMED'
    redirectTimer = window.setTimeout(() => router.replace(redirectTarget()), 1100)
  } catch {
    phase.value = 'ERROR'
    errorMessage.value = '登录未完成，请刷新二维码后重新扫码。'
  } finally {
    exchanging.value = false
  }
}

async function renew() {
  clearTimeout(pollTimer)
  exchanging.value = false
  consecutiveFailures = 0
  errorMessage.value = ''
  scannedDevice.value = ''
  phase.value = 'loading'
  try {
    const created = await createQrSession()
    const stored: StoredSession = {
      ticket: created.ticket,
      secret: created.secret,
      qrContent: created.qrContent,
      expiresAt: Date.now() + created.expiresIn * 1000,
      pollIntervalMs: created.pollIntervalMs
    }
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(stored))
    session.value = stored
    totalSeconds.value = created.expiresIn
    remaining.value = created.expiresIn
    await nextTick()
    await renderQr(created.qrContent)
    phase.value = 'WAITING'
    startTick()
    schedulePoll(0)
  } catch {
    phase.value = 'ERROR'
    errorMessage.value = '无法生成登录二维码，请检查后端后重试。'
  }
}

function handleVisibility() {
  if (document.visibilityState === 'visible' && ['WAITING', 'SCANNED'].includes(phase.value)) {
    schedulePoll(0)
  } else {
    clearTimeout(pollTimer)
  }
}

onMounted(async () => {
  document.addEventListener('visibilitychange', handleVisibility)

  if (route.query.qr) {
    scannerMode.value = true
    return
  }

  const stored = restore()
  if (stored) {
    session.value = stored
    const left = Math.max(1, Math.ceil((stored.expiresAt - Date.now()) / 1000))
    totalSeconds.value = left
    remaining.value = left
    await nextTick()
    await renderQr(stored.qrContent)
    phase.value = 'WAITING'
    startTick()
    schedulePoll(0)
    return
  }

  await renew()
})

onBeforeUnmount(() => {
  document.removeEventListener('visibilitychange', handleVisibility)
  clearTimeout(pollTimer)
  clearInterval(tickTimer)
  clearTimeout(redirectTimer)
})
</script>

<template>
  <div class="auth" lang="zh-CN">
    <aside class="auth__visual">
      <img src="/images/hero-desktop.png" alt="" />
      <div class="auth__overlay">
        <span class="auth__logo">SHOP.CO</span>
        <p class="auth__tagline">扫一扫，确认即登录</p>
        <p class="auth__note">
          使用 Android App 一步登录此浏览器，公用电脑上无需输入密码。
        </p>
      </div>
    </aside>

    <main class="auth__panel">
      <RouterLink to="/" class="auth__back">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="M19 12H5M11 6l-6 6 6 6" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                stroke-linejoin="round" />
        </svg>
        返回商城
      </RouterLink>

      <div v-if="scannerMode" class="card">
        <p class="overline">需要 App</p>
        <h1 class="card__title">请在 App 内扫码</h1>
        <p class="card__lead">
          该地址只是二维码的内容。请打开 SHOP.CO Android App，点击扫码图标，对准电脑屏幕上的二维码。
        </p>
        <RouterLink to="/" class="btn btn--block">返回商城</RouterLink>
      </div>

      <div v-else class="card">
        <p class="overline">账户</p>
        <h1 class="card__title">扫码登录</h1>
        <p class="card__lead">打开 SHOP.CO App，扫描二维码即可登录，无需密码。</p>

        <div class="qr">
          <canvas ref="canvas" class="qr__canvas" aria-label="登录二维码"></canvas>
          <div v-if="phase === 'loading'" class="qr__mask">
            <span class="spinner" aria-hidden="true"></span>
          </div>
          <div v-else-if="phase === 'SCANNED'" class="qr__mask qr__mask--scanned">
            <svg width="44" height="44" viewBox="0 0 24 24" fill="none" aria-hidden="true">
              <circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="1.6" />
              <path d="m7.5 12.5 3 3 6-6.5" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                    stroke-linejoin="round" />
            </svg>
            <span>已扫描</span>
          </div>
          <div v-else-if="phase === 'CONFIRMED'" class="qr__mask qr__mask--ok">
            <svg width="52" height="52" viewBox="0 0 24 24" fill="none" aria-hidden="true">
              <circle cx="12" cy="12" r="10" fill="currentColor" />
              <path d="m7.5 12.5 3 3 6-6.5" stroke="#fff" stroke-width="1.8" stroke-linecap="round"
                    stroke-linejoin="round" />
            </svg>
            <span>已登录</span>
          </div>
          <div v-else-if="phase === 'EXPIRED' || phase === 'CANCELED'" class="qr__mask qr__mask--dim"></div>
        </div>

        <div v-if="phase === 'WAITING' || phase === 'SCANNED'" class="progress" aria-hidden="true">
          <span :style="{ width: `${progress}%` }"></span>
        </div>

        <div class="status" aria-live="polite">
          <p class="status__title">{{ statusText }}</p>
          <p v-if="phase === 'WAITING' || phase === 'SCANNED'" class="status__meta">
            剩余 {{ countdown }}
          </p>
          <p v-if="exchanging" class="status__meta">正在完成登录…</p>
        </div>

        <button v-if="canRefresh" class="btn btn--block" type="button" @click="renew">刷新二维码</button>

        <p class="footnote">
          请勿扫描来源不明的二维码。二维码 3 分钟内有效，仅可使用一次。
        </p>
      </div>
    </main>
  </div>
</template>

<style scoped>
.auth {
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
  grid-template-rows: 100%;
  height: 100vh;
  height: 100dvh;
  overflow: hidden;
  background: var(--paper);
}

.auth__visual {
  position: relative;
  overflow: hidden;
  min-height: 0;
  background: var(--surface);
}

.auth__visual img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center 18%;
}

.auth__visual::after {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(0, 0, 0, 0.1) 0%, rgba(0, 0, 0, 0.72) 100%);
}

.auth__overlay {
  position: absolute;
  left: 48px;
  right: 48px;
  bottom: 48px;
  z-index: 1;
  color: #fff;
}

.auth__logo {
  font-family: 'Archivo Black', sans-serif;
  font-size: 28px;
  letter-spacing: -0.5px;
}

.auth__tagline {
  margin-top: 20px;
  font-family: 'Microsoft YaHei', 'PingFang SC', 'Noto Sans SC', sans-serif;
  font-weight: 800;
  letter-spacing: 0;
  text-transform: none;
  font-family: 'Archivo Black', sans-serif;
  font-size: clamp(32px, 3.4vw, 48px);
  text-transform: uppercase;
  line-height: 1.05;
}

.auth__note {
  margin-top: 16px;
  max-width: 420px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.72);
}

.auth__panel {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-start;
  overflow-y: auto;
  padding: 32px 24px;
}

.auth__back {
  position: absolute;
  top: 32px;
  right: 40px;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--muted);
}

.auth__back:hover {
  color: var(--ink);
}

.card {
  width: min(420px, 100%);
  margin: auto 0;
}

.card__title {
  margin-top: 8px;
  font-size: clamp(30px, 3vw, 38px);
  font-family: 'Microsoft YaHei', 'PingFang SC', 'Noto Sans SC', sans-serif;
  font-weight: 800;
  letter-spacing: 0;
  text-transform: none;
}

.card__lead {
  margin: 10px 0 20px;
  font-size: 14px;
  color: var(--muted);
}

.qr {
  position: relative;
  width: 240px;
  height: 240px;
  margin: 0 auto;
  padding: 16px;
  border: 1px solid var(--line);
  border-radius: var(--radius-lg);
  background: #fff;
}

.qr__canvas {
  width: 208px;
  height: 208px;
  display: block;
}

.qr__mask {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  border-radius: var(--radius-lg);
  background: rgba(255, 255, 255, 0.86);
  backdrop-filter: blur(3px);
  font-size: 13px;
  font-weight: 500;
}

.qr__mask--scanned {
  color: var(--ink);
}

.qr__mask--ok {
  color: #1a7f37;
  background: rgba(255, 255, 255, 0.92);
}

.qr__mask--dim {
  background: rgba(255, 255, 255, 0.76);
  backdrop-filter: grayscale(1);
}

.spinner {
  width: 26px;
  height: 26px;
  border: 2px solid rgba(0, 0, 0, 0.15);
  border-top-color: var(--ink);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.progress {
  height: 3px;
  margin: 14px auto 0;
  width: 240px;
  border-radius: 3px;
  background: var(--surface);
  overflow: hidden;
}

.progress span {
  display: block;
  height: 100%;
  background: var(--ink);
  transition: width 1s linear;
}

.status {
  min-height: 64px;
  margin-top: 14px;
  text-align: center;
}

.status__title {
  font-size: 15px;
  font-weight: 500;
}

.status__meta {
  margin-top: 6px;
  font-size: 13px;
  color: var(--muted);
}

.footnote {
  margin-top: 14px;
  font-size: 12px;
  line-height: 1.6;
  color: var(--faint);
  text-align: center;
}

@media (max-width: 900px) {
  .auth {
    grid-template-columns: 1fr;
  }

  .auth__visual {
    display: none;
  }

  .auth__panel {
    min-height: 100vh;
  }

  .auth__back {
    position: static;
    align-self: flex-end;
    margin-bottom: 32px;
  }
}

@media (max-width: 420px) {
  .qr {
    width: 100%;
    height: auto;
  }

  .qr__canvas {
    width: 100%;
    height: auto;
  }
}
</style>
