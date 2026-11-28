<script setup lang="ts">
import { reactive, watch, computed } from 'vue'
import type { Store, Status } from '../api'
import { useI18n } from '../i18n'
import SelectBox from './SelectBox.vue'
import NumberField from './NumberField.vue'

const props = defineProps<{ model: Store | null }>()
const emit = defineEmits<{ (e: 'save', s: Store): void; (e: 'cancel'): void }>()
const { t } = useI18n()

const empty = (): Store => ({ name: '', city: '', address: '', manager: '', status: 'OPEN', employees: 0, monthlyRevenue: 0 })
const form = reactive<Store>(empty())
watch(() => props.model, (m) => Object.assign(form, m ? { ...m } : empty()), { immediate: true })

const statusOptions = computed(() => [
  { value: 'OPEN', label: t('status.OPEN') },
  { value: 'CLOSED', label: t('status.CLOSED') },
  { value: 'REMODELING', label: t('status.REMODELING') }
])
</script>

<template>
  <form class="card grid" @submit.prevent="emit('save', { ...form })">
    <h3 style="margin:0">{{ form.id ? t('form.edit') : t('form.new') }}</h3>
    <div class="row">
      <label class="field" style="flex:2">
        <span>{{ t('form.name') }}</span>
        <input v-model="form.name" required />
      </label>
      <label class="field" style="flex:1">
        <span>{{ t('form.city') }}</span>
        <input v-model="form.city" required />
      </label>
    </div>
    <div class="row">
      <label class="field" style="flex:2">
        <span>{{ t('form.address') }}</span>
        <input v-model="form.address" />
      </label>
      <label class="field" style="flex:1">
        <span>{{ t('form.manager') }}</span>
        <input v-model="form.manager" />
      </label>
    </div>
    <div class="row">
      <label class="field" style="flex:1">
        <span>{{ t('form.status') }}</span>
        <SelectBox :modelValue="form.status" @update:modelValue="(v: string) => form.status = v as Status" :options="statusOptions" />
      </label>
      <label class="field" style="flex:1">
        <span>{{ t('form.employees') }}</span>
        <NumberField v-model="form.employees" :min="0" />
      </label>
      <label class="field" style="flex:1">
        <span>{{ t('form.revenue') }}</span>
        <NumberField v-model="form.monthlyRevenue" :min="0" :step="1000" />
      </label>
    </div>
    <div class="row">
      <button type="submit">{{ t('common.save') }}</button>
      <button type="button" class="secondary" @click="emit('cancel')">{{ t('common.cancel') }}</button>
    </div>
  </form>
</template>
