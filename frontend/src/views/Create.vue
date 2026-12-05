<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { createDocument } from '../api'
import type { ValidationError } from '../types'

const router = useRouter()
const form = ref({ title: '', description: '', category: 'RECHNUNG' as const, tags: '', expiryDate: '' })
const file = ref<File | null>(null)
const fieldErrors = ref<Record<string, string>>({})
const globalError = ref('')
const saving = ref(false)

function onFile(e: Event) {
  file.value = (e.target as HTMLInputElement).files?.[0] ?? null
  if (file.value && file.value.size > 10 * 1024 * 1024) {
    globalError.value = 'Datei zu groß, max. 10 MB erlaubt'
    file.value = null
  } else globalError.value = ''
}

async function submit() {
  fieldErrors.value = {}; globalError.value = ''; saving.value = true
  const payload = {
    title: form.value.title,
    description: form.value.description || undefined,
    category: form.value.category,
    tags: form.value.tags.split(',').map(t => t.trim()).filter(Boolean),
    expiryDate: form.value.expiryDate || undefined
  }
  try {
    const created = await createDocument(payload, file.value)
    router.push(`/details/${created.id}`)
  } catch (err: any) {
    const data = err.response?.data
    if (data?.errors) {
      data.errors.forEach((e: ValidationError) => fieldErrors.value[e.field] = e.message)
    } else {
      globalError.value = data?.message || 'Speichern fehlgeschlagen'
    }
  } finally { saving.value = false }
}
</script>

<template>
  <div class="card">
    <h2 style="margin-top:0;">Neues Dokument anlegen</h2>
    <form @submit.prevent="submit">
      <label>Titel *</label>
      <input v-model="form.title" placeholder="z.B. Mietvertrag 2026" />
      <p v-if="fieldErrors.title" class="error">{{ fieldErrors.title }}</p>

      <label>Beschreibung (optional, max. 2000)</label>
      <textarea v-model="form.description" rows="3" placeholder="Worum geht es?" />
      <p v-if="fieldErrors.description" class="error">{{ fieldErrors.description }}</p>

      <label>Kategorie *</label>
      <select v-model="form.category">
        <option value="RECHNUNG">RECHNUNG</option>
        <option value="VERTRAG">VERTRAG</option>
        <option value="SONSTIGES">SONSTIGES</option>
      </select>
      <p v-if="fieldErrors.category" class="error">{{ fieldErrors.category }}</p>

      <label>Tags (optional, zwischen 1-10 Zeichen, komma-getrennt)</label>
      <input v-model="form.tags" placeholder="z.B. wichtig, steuer, 2026" />
      <p v-if="fieldErrors.tags" class="error">{{ fieldErrors.tags }}</p>

      <label>Ablaufdatum (optional, muss in Zukunft liegen)</label>
      <input type="date" v-model="form.expiryDate" />
      <p v-if="fieldErrors.expiryDate" class="error">{{ fieldErrors.expiryDate }}</p>

      <label>Datei (PDF, PNG, JPG, DOCX, XLSX, max. 10 MB)</label>
      <input type="file" accept=".pdf,.png,.jpg,.jpeg,.docx,.xlsx" @change="onFile" />

      <p v-if="globalError" class="error" style="font-size:14px;">{{ globalError }}</p>

      <div style="display:flex; gap:10px; margin-top:16px;">
        <button class="primary" :disabled="saving">{{ saving ? 'Speichern...' : 'Anlegen' }}</button>
        <button type="button" class="secondary" @click="router.push('/')">Abbrechen</button>
      </div>
    </form>
  </div>
</template>