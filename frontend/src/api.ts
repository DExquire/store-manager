export type Status = 'OPEN' | 'CLOSED' | 'REMODELING'

export interface Store {
  id?: number
  name: string
  city: string
  address: string
  manager: string
  status: Status
  employees: number
  monthlyRevenue: number
}

export interface Stats {
  totalStores: number
  openStores: number
  employees: number
  monthlyRevenue: number
  byCity: Record<string, number>
}

export interface Page<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  last: boolean
}

export interface AuthResult {
  token: string
  username: string
  role: string
}

const API_BASE = import.meta.env.VITE_API_BASE || '/api'
const BASE = `${API_BASE}/stores`

/* ---- JWT token handling ---- */
let token: string | null = localStorage.getItem('token')
export function setToken(t: string | null) {
  token = t
  if (t) localStorage.setItem('token', t)
  else localStorage.removeItem('token')
}
export function getToken() { return token }

function headers(withBody = false): Record<string, string> {
  const h: Record<string, string> = {}
  if (withBody) h['Content-Type'] = 'application/json'
  if (token) h['Authorization'] = `Bearer ${token}`
  return h
}

async function json<T>(r: Response): Promise<T> {
  if (!r.ok) {
    let msg = `${r.status} ${r.statusText}`
    try {
      const body = await r.json()
      if (body?.message) msg = body.message
    } catch {
      /* ignore non-JSON error bodies */
    }
    throw new Error(msg)
  }
  return r.status === 204 ? (undefined as T) : r.json()
}

export const auth = {
  login: (username: string, password: string) =>
    fetch(`${API_BASE}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password })
    }).then(json<AuthResult>)
}

export const api = {
  list: () =>
    fetch(`${BASE}?size=500&sort=name,asc`, { headers: headers() })
      .then(json<Page<Store>>)
      .then((p) => p.content),
  stats: () => fetch(`${BASE}/stats`, { headers: headers() }).then(json<Stats>),
  create: (s: Store) =>
    fetch(BASE, { method: 'POST', headers: headers(true), body: JSON.stringify(s) }).then(json<Store>),
  update: (id: number, s: Store) =>
    fetch(`${BASE}/${id}`, { method: 'PUT', headers: headers(true), body: JSON.stringify(s) }).then(json<Store>),
  remove: (id: number) => fetch(`${BASE}/${id}`, { method: 'DELETE', headers: headers() }).then(json<void>)
}
