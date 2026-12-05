<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'
</script>

<template>
  <div class="app">
    <header class="header">
      <RouterLink to="/" class="logo">📁 MiniArchiv</RouterLink>
      <RouterLink to="/create" class="add-btn" title="Neues Dokument anlegen">+</RouterLink>
    </header>
    <main>
      <RouterView />
    </main>
  </div>
</template>

<style>
* { box-sizing: border-box; }
body { margin: 0; font-family: system-ui, -apple-system, sans-serif; background: #f6f7f9; color: #1a1a1a; }
.app { max-width: 900px; margin: 0 auto; padding: 0 16px 40px; }
.header { display: flex; justify-content: space-between; align-items: center; padding: 20px 0; }
.logo { font-size: 22px; font-weight: 800; text-decoration: none; color: #1a1a1a; }
.add-btn {
  width: 44px; height: 44px; border-radius: 50%; background: #2563eb; color: white;
  display: flex; align-items: center; justify-content: center;
  font-size: 28px; font-weight: 300; line-height: 1; text-decoration: none;
  box-shadow: 0 4px 12px rgba(37,99,235,.3);
}
.add-btn:hover { background: #1d4ed8; }
.card { background: white; border-radius: 12px; padding: 20px; box-shadow: 0 1px 4px rgba(0,0,0,.06); }
input, textarea, select { width: 100%; padding: 10px 12px; border: 1px solid #ddd; border-radius: 8px; font-size: 15px; margin-bottom: 4px; }
button.primary { background: #2563eb; color: white; border: none; padding: 11px 18px; border-radius: 8px; font-size: 15px; cursor: pointer; }
button.primary:disabled { opacity: .6; }
button.danger { background: #dc2626; color: white; border: none; padding: 11px 18px; border-radius: 8px; cursor: pointer; }
button.secondary { background: #e5e7eb; border: none; padding: 11px 18px; border-radius: 8px; cursor: pointer; }
.error { color: #dc2626; font-size: 13px; margin: 2px 0 10px; }
</style>