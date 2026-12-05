import { createRouter, createWebHistory } from 'vue-router'
import Dashboard from '../views/Dashboard.vue'
import Create from '../views/Create.vue'
import Details from '../views/Details.vue'

export const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'dashboard', component: Dashboard },
    { path: '/create', name: 'create', component: Create },
    { path: '/details/:id', name: 'details', component: Details, props: true }
  ]
})