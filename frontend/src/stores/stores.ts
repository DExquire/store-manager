import { defineStore } from 'pinia'
import { api, type Store, type Stats } from '../api'

export const useStoreStore = defineStore('stores', {
  state: () => ({ items: [] as Store[], stats: null as Stats | null, error: '' }),
  actions: {
    async load() {
      try { this.items = await api.list(); this.stats = await api.stats() }
      catch (e) { this.error = String(e) }
    },
    async save(s: Store) { s.id ? await api.update(s.id, s) : await api.create(s); await this.load() },
    async remove(id: number) { await api.remove(id); await this.load() }
  }
})
