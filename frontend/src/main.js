import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import App from './App.vue'
import MemberList from './components/MemberList.vue'
import MemberDetail from './components/MemberDetail.vue'
import Statistics from './components/Statistics.vue'

const routes = [
  { path: '/', component: MemberList },
  { path: '/member/:id', component: MemberDetail },
  { path: '/statistics', component: Statistics }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

createApp(App).use(router).mount('#app')
