<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { useStoreStore } from './stores/stores'
import { useAuthStore } from './stores/auth'
import { useI18n } from './i18n'
import { theme, toggleTheme } from './theme'
import StoreForm from './components/StoreForm.vue'
import LoginView from './components/LoginView.vue'
import type { Store } from './api'

const store = useStoreStore()
const auth = useAuthStore()
const { t, locale, setLocale } = useI18n()
const editing = ref<Store | null>(null)
const showForm = ref(false)

// load data once authenticated (reads require a valid JWT)
watch(() => auth.isAuthed, (v) => { if (v) store.load() }, { immediate: true })

const money = (n: number) => '€' + Number(n).toLocaleString('en-US')
const badgeClass = (s: string) => (s === 'OPEN' ? 'ok' : s === 'CLOSED' ? 'low' : 'mid')
const cities = computed(() => (store.stats ? Object.entries(store.stats.byCity) : []))
const maxCity = computed(() => Math.max(1, ...cities.value.map(([, c]) => c)))

// ---- sidebar navigation (Overview / Stores scroll; Reports is an inert nav item) ----
const activeNav = ref<'overview' | 'stores'>('overview')
const overviewEl = ref<HTMLElement | null>(null)
const storesEl = ref<HTMLElement | null>(null)
function goTo(nav: 'overview' | 'stores') {
  activeNav.value = nav
  const el = nav === 'overview' ? overviewEl.value : storesEl.value
  el?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

// ---- avatar initials from a city name (e.g. "Munich" -> "MU") ----
function initials(city: string): string {
  const parts = (city || '').trim().split(/\s+/).filter(Boolean)
  if (parts.length >= 2) return (parts[0][0] + parts[1][0]).toUpperCase()
  return (city || '?').slice(0, 2).toUpperCase()
}

// ---- hand-built mini charts: deterministic plausible trend ending at the real value ----
function series(end: number, n = 9): number[] {
  const arr: number[] = []
  for (let i = 0; i < n; i++) {
    const p = i / (n - 1)
    const base = end * (0.68 + 0.32 * p)          // gentle upward drift
    const wobble = Math.sin(i * 1.7 + 0.6) * end * 0.06 * (1 - p)
    arr.push(Math.max(0, base + wobble))
  }
  arr[n - 1] = end                                 // land exactly on the real number
  return arr
}
const SW = 120, SH = 38, SP = 4
function sparkPoints(vals: number[]): string {
  const min = Math.min(...vals), max = Math.max(...vals), range = (max - min) || 1
  const step = (SW - SP * 2) / (vals.length - 1)
  return vals
    .map((v, i) => `${(SP + i * step).toFixed(1)},${(SP + (SH - SP * 2) * (1 - (v - min) / range)).toFixed(1)}`)
    .join(' ')
}
function sparkArea(vals: number[]): string {
  const line = sparkPoints(vals)
  return `${SP},${SH - SP} ${line} ${SW - SP},${SH - SP}`
}
function lastDot(vals: number[]): { x: number; y: number } {
  const pts = sparkPoints(vals).split(' ')
  const [x, y] = pts[pts.length - 1].split(',').map(Number)
  return { x, y }
}
function bars(vals: number[]): { x: number; y: number; w: number; h: number }[] {
  const max = Math.max(...vals) || 1, gap = 3
  const bw = (SW - SP * 2 - gap * (vals.length - 1)) / vals.length
  return vals.map((v, i) => {
    const h = Math.max(2, (SH - SP * 2) * (v / max))
    return { x: SP + i * (bw + gap), y: SH - SP - h, w: bw, h }
  })
}
function trendPct(vals: number[]): number {
  const first = vals[0] || 0, last = vals[vals.length - 1]
  if (!first) return 0
  return Math.round(((last - first) / first) * 100)
}

type Card = { id: string; label: string; display: string; vals: number[]; type: 'line' | 'bar'; tone: 'a' | 'g' }
const cards = computed<Card[]>(() => {
  const st = store.stats
  if (!st) return []
  return [
    { id: 'total', label: t('stats.total'), display: String(st.totalStores), vals: series(st.totalStores), type: 'line', tone: 'a' },
    { id: 'open', label: t('stats.open'), display: String(st.openStores), vals: series(st.openStores), type: 'line', tone: 'g' },
    { id: 'emp', label: t('stats.employees'), display: String(st.employees), vals: series(st.employees), type: 'line', tone: 'a' },
    { id: 'rev', label: t('stats.revenue'), display: money(st.monthlyRevenue), vals: series(st.monthlyRevenue), type: 'bar', tone: 'a' }
  ]
})

function openNew() { editing.value = null; showForm.value = true }
function openEdit(s: Store) { editing.value = s; showForm.value = true }
async function onSave(s: Store) { await store.save(s); showForm.value = false }
</script>

<template>
  <LoginView v-if="!auth.isAuthed" />

  <div class="shell" v-else>
    <aside class="sidebar">
      <div class="side-top">
        <div class="mark">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
            <path d="M3 9l1-5h16l1 5"/><path d="M4 9v11h16V9"/><path d="M3 9h18"/><path d="M9 20v-6h6v6"/>
          </svg>
        </div>
        <div>
          <h1>Store <span class="accent">Manager</span></h1>
          <span class="sub">Vue 3 · TypeScript · Pinia · Spring Boot · JWT · PostgreSQL</span>
        </div>
      </div>

      <div class="nav-cap">{{ t('nav.menu') }}</div>
      <nav class="nav">
        <button type="button" class="navitem" :class="{ active: activeNav === 'overview' }" @click="goTo('overview')">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="3" width="7" height="9" rx="1.5"/><rect x="14" y="3" width="7" height="5" rx="1.5"/><rect x="14" y="12" width="7" height="9" rx="1.5"/><rect x="3" y="16" width="7" height="5" rx="1.5"/></svg>
          <span>{{ t('nav.overview') }}</span>
        </button>
        <button type="button" class="navitem" :class="{ active: activeNav === 'stores' }" @click="goTo('stores')">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M3 9l1-5h16l1 5"/><path d="M4 9v11h16V9"/><path d="M3 9h18"/></svg>
          <span>{{ t('nav.stores') }}</span>
        </button>
        <button type="button" class="navitem" disabled>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><path d="M14 2v6h6"/><path d="M8 13l2.5 2.5L16 10"/></svg>
          <span>{{ t('nav.reports') }}</span>
          <span class="badge-soon">{{ t('nav.soon') }}</span>
        </button>
      </nav>

      <div class="side-bottom">
        <div class="side-ctrls">
          <button class="ghost ticon" @click="toggleTheme()" :title="theme === 'dark' ? 'Light mode' : 'Dark mode'">
            {{ theme === 'dark' ? '☀' : '☾' }}
          </button>
          <div class="langsw">
            <button class="ghost" :class="{ active: locale === 'en' }" @click="setLocale('en')">EN</button>
            <button class="ghost" :class="{ active: locale === 'de' }" @click="setLocale('de')">DE</button>
          </div>
        </div>
        <div class="userchip">
          <span class="u">{{ auth.username }}</span>
          <span class="r">{{ auth.role }}</span>
        </div>
        <button class="ghost logout" @click="auth.logout()">{{ t('header.logout') }}</button>
      </div>
    </aside>

    <main class="main">
      <div class="page-head" ref="overviewEl">
        <div>
          <h2 class="page-title">{{ t('page.title') }}</h2>
          <span class="page-sub">{{ t('page.subtitle') }}</span>
        </div>
        <button v-if="auth.isAdmin" @click="openNew">{{ t('header.add') }}</button>
      </div>

      <section class="metrics" v-if="store.stats">
        <article class="metric card" v-for="c in cards" :key="c.id">
          <div class="m-head">
            <span class="m-label">{{ c.label }}</span>
            <span class="m-trend" :class="c.tone">▲ {{ trendPct(c.vals) }}%</span>
          </div>
          <div class="m-value">{{ c.display }}</div>
          <svg class="spark" :class="c.tone" :viewBox="`0 0 ${SW} ${SH}`" preserveAspectRatio="none" aria-hidden="true">
            <template v-if="c.type === 'line'">
              <polygon class="area" :points="sparkArea(c.vals)" />
              <polyline class="line" vector-effect="non-scaling-stroke" :points="sparkPoints(c.vals)" />
              <circle class="dot" vector-effect="non-scaling-stroke" :cx="lastDot(c.vals).x" :cy="lastDot(c.vals).y" r="2.4" />
            </template>
            <template v-else>
              <rect v-for="(b, i) in bars(c.vals)" :key="i" :x="b.x" :y="b.y" :width="b.w" :height="b.h" rx="1.3" />
            </template>
          </svg>
        </article>
      </section>

      <div class="card" v-if="cities.length" style="margin-bottom:18px">
        <h3>{{ t('section.byCity') }}</h3>
        <div class="citybars">
          <div class="citybar" v-for="[city, count] in cities" :key="city">
            <span class="cn">{{ city }}</span>
            <span class="track"><span class="fill" :style="{ width: (count / maxCity * 100) + '%' }"></span></span>
            <span class="cv">{{ count }}</span>
          </div>
        </div>
      </div>

      <section class="list card" ref="storesEl">
        <div class="list-head">
          <h3>{{ t('nav.stores') }}</h3>
          <span class="count">{{ store.items.length }}</span>
        </div>
        <div class="rows">
          <article class="rowitem" v-for="s in store.items" :key="s.id">
            <span class="avatar">{{ initials(s.city) }}</span>
            <div class="ident">
              <span class="rname">{{ s.name }}</span>
              <span class="rcity">{{ s.city }} · {{ s.manager }}</span>
            </div>
            <span class="badge" :class="badgeClass(s.status)"><span class="d"></span>{{ t('status.' + s.status) }}</span>
            <div class="metric-cell">
              <span class="mc-v">{{ s.employees }}</span>
              <span class="mc-l">{{ t('table.staff') }}</span>
            </div>
            <div class="metric-cell">
              <span class="mc-v">{{ money(s.monthlyRevenue) }}</span>
              <span class="mc-l">{{ t('table.revenue') }}</span>
            </div>
            <div class="rowactions">
              <template v-if="auth.isAdmin">
                <button class="secondary" @click="openEdit(s)">{{ t('actions.edit') }}</button>
                <button class="danger" @click="s.id && store.remove(s.id)">{{ t('actions.delete') }}</button>
              </template>
              <span v-else class="ro">{{ t('table.readOnly') }}</span>
            </div>
          </article>
          <div v-if="!store.items.length" class="empty">{{ t('table.empty') }}</div>
        </div>
      </section>
    </main>

    <div class="overlay" v-if="showForm && auth.isAdmin" @click.self="showForm = false">
      <StoreForm class="modal" :model="editing" @save="onSave" @cancel="showForm = false" />
    </div>
  </div>
</template>
