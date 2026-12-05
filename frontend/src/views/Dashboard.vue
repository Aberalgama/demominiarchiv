<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { RouterLink } from 'vue-router'
import { fetchDocuments } from '../api'
import type { Document } from '../types'

const docs = ref<Document[]>([])
const search = ref('')
const category = ref('')
const tag = ref('')
const loading = ref(false)
const error = ref('')
const total = ref(0)

async function load() {
  loading.value = true
  error.value = ''
  try {
    const data = await fetchDocuments({
      search: search.value || undefined,
      category: category.value || undefined,
      tag: tag.value || undefined,
      page: 0
    })
    docs.value = data.content
    total.value = data.totalElements
  } catch {
    error.value = 'Dokumente konnten nicht geladen werden. Läuft das Backend auf Port 8080?'
  } finally {
    loading.value = false
  }
}

onMounted(load)
watch([search, category, tag], load)
</script>

<template>
  <div>
    <div class="card" style="margin-bottom: 16px;">
      <div style="display:flex; gap:10px; flex-wrap: wrap;">
        <input v-model="search" placeholder="🔍 Suche in Titel und Beschreibung..." style="flex:2; min-width:200px;" />
        <select v-model="category" style="flex:1; min-width:140px;">
          <option value="">Alle Kategorien</option>
          <option value="RECHNUNG">RECHNUNG</option>
          <option value="VERTRAG">VERTRAG</option>
          <option value="SONSTIGES">SONSTIGES</option>
        </select>
        <input v-model="tag" placeholder="Filter nach Tag" style="flex:1; min-width:140px;" />
      </div>
    </div>

    <!-- Laden -->
    <p v-if="loading" style="text-align:center; color:#666;">Laden...</p>

    <!-- Fehler -->
    <div v-else-if="error" class="card" style="text-align:center; color:#dc2626;">{{ error }}</div>

    <!-- Leerer Zustand -->
    <div v-else-if="docs.length === 0" class="card" style="text-align:center; padding: 48px 20px;">
      <div style="font-size:48px; margin-bottom:12px;">📭</div>
      <h2 style="margin:0 0 8px;">Noch keine Dokumente</h2>
      <p style="color:#666; margin:0 0 20px;">
        Es gibt noch keine Dokumente.
        <span v-if="search || category || tag">Versuch es mit einem anderen Filter.</span>
        <span v-else>Leg dein erstes Dokument an, um loszulegen.</span>
      </p>
      <RouterLink to="/create">
        <button class="primary">+ Erstes Dokument anlegen</button>
      </RouterLink>
    </div>

    <!-- Liste -->
    <div v-else>
      <p style="color:#666; font-size:14px;">{{ total }} Dokument(e) gefunden</p>
      <div v-for="d in docs" :key="d.id" class="card" style="margin-bottom:12px;">
        <RouterLink :to="`/details/${d.id}`" style="text-decoration:none; color:inherit;">
          <div style="display:flex; justify-content:space-between; align-items:start;">
            <div>
              <strong style="font-size:17px;">{{ d.title }}</strong>
              <div style="color:#666; font-size:14px; margin-top:4px;">{{ d.description || 'Keine Beschreibung' }}</div>
              <div style="margin-top:8px; display:flex; gap:6px; flex-wrap:wrap;">
                <span style="background:#eff6ff; color:#2563eb; padding:3px 8px; border-radius:20px; font-size:12px;">{{ d.category }}</span>
                <span v-for="t in d.tags" :key="t" style="background:#f3f4f6; padding:3px 8px; border-radius:20px; font-size:12px;">#{{ t }}</span>
                <span v-if="d.hasFile" style="font-size:12px;">📎 {{ d.fileName }}</span>
              </div>
            </div>
            <span style="color:#999; font-size:13px; white-space:nowrap;">{{ new Date(d.createdAt).toLocaleDateString('de-DE') }}</span>
          </div>
        </RouterLink>
      </div>
    </div>
  </div>
</template>

<style scoped>
.fab {
  position: fixed; right: 24px; bottom: 24px;
  width: 56px; height: 56px; border-radius: 50%;
  background: #2563eb; color: white;
  display: flex; align-items: center; justify-content: center;
  font-size: 32px; text-decoration: none;
  box-shadow: 0 6px 20px rgba(37,99,235,.4);
}
.fab:hover { background: #1d4ed8; }
</style>