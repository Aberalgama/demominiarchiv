<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { fetchDocument, updateDocument, deleteDocument } from '../api'
import type { Document, Category } from '../types'

const route = useRoute(); const router = useRouter()
const id = Number(route.params.id)
const doc = ref<Document | null>(null)
const loading = ref(true); const error = ref('')
const editing = ref(false)
const form = ref<{ title: string; description: string; category: Category; tags: string; expiryDate: string }>({
  title: '',
  description: '',
  category: 'RECHNUNG',
  tags: '',
  expiryDate: ''
})
const fieldErrors = ref<Record<string,string>>({})

async function load() {
  try { 
    doc.value = await fetchDocument(id); 
    form.value = { 
      title: doc.value.title, 
      description: doc.value.description || '', 
      category: doc.value.category, 
      tags: doc.value.tags.join(', '), 
      expiryDate: doc.value.expiryDate || '' 
    } 
  }
  catch { 
    error.value = 'Dokument nicht gefunden' 
  } finally { loading.value = false }
}
onMounted(load)

async function save() {
  fieldErrors.value = {}
  try {
    await updateDocument(id, { title: form.value.title, description: form.value.description, category: form.value.category, tags: form.value.tags.split(',').map(t=>t.trim()).filter(Boolean), expiryDate: form.value.expiryDate || undefined })
    editing.value = false; await load()
  } catch (err: any) {
    err.response?.data?.errors?.forEach((e: any) => fieldErrors.value[e.field] = e.message)
  }
}

async function remove() {
  if (!confirm('Dokument wirklich löschen? Das kann nicht rückgängig gemacht werden.')) return
  await deleteDocument(id)
  router.push('/')
}
</script>

<template>
  <div>
    <p v-if="loading">Laden...</p>
    <p v-else-if="error" class="card" style="color:#dc2626;">{{ error }}</p>
    <div v-else-if="doc" class="card">
      <div v-if="!editing">
        <h2 style="margin-top:0;">{{ doc.title }}</h2>
        <p>{{ doc.description || 'Keine Beschreibung' }}</p>
        <p><strong>Kategorie:</strong> {{ doc.category }} | <strong>Erstellt:</strong> {{ new Date(doc.createdAt).toLocaleString('de-DE') }}</p>
        <p v-if="doc.expiryDate"><strong>Ablaufdatum:</strong> {{ doc.expiryDate }}</p>
        <p><strong>Tags:</strong> {{ doc.tags.length ? doc.tags.join(', ') : 'Keine' }}</p>
        <p v-if="doc.hasFile">📎 <a :href="`/api/documents/${doc.id}/download`" target="_blank">{{ doc.fileName }} herunterladen</a></p>
        <div style="display:flex; gap:10px; margin-top:20px;">
          <button class="primary" @click="editing = true">Bearbeiten</button>
          <button class="danger" @click="remove">Löschen</button>
          <button class="secondary" @click="router.push('/')">Zurück</button>
        </div>
      </div>
      <div v-else>
        <h3>Bearbeiten</h3>
        <input v-model="form.title" /><p v-if="fieldErrors.title" class="error">{{ fieldErrors.title }}</p>
        <textarea v-model="form.description" rows="3" />
        <select v-model="form.category"><option>RECHNUNG</option><option>VERTRAG</option><option>SONSTIGES</option></select>
        <input v-model="form.tags" placeholder="Tags, komma-getrennt" />
        <input type="date" v-model="form.expiryDate" /><p v-if="fieldErrors.expiryDate" class="error">{{ fieldErrors.expiryDate }}</p>
        <div style="display:flex; gap:10px; margin-top:12px;">
          <button class="primary" @click="save">Speichern</button>
          <button class="secondary" @click="editing = false">Abbrechen</button>
        </div>
      </div>
    </div>
  </div>
</template>