import { createRouter, createWebHistory } from 'vue-router'
import HomePage from '../pages/HomePage.vue'
import LoginPage from '../pages/LoginPage.vue'
import MyPage from '../pages/MyPage.vue'
import MyTeamsPage from '../pages/MyTeamsPage.vue'
import RegisterPage from '../pages/RegisterPage.vue'
import TeamCreatePage from '../pages/TeamCreatePage.vue'
import TeamDetailPage from '../pages/TeamDetailPage.vue'
import TournamentCreatePage from '../pages/TournamentCreatePage.vue'
import TournamentDetailPage from '../pages/TournamentDetailPage.vue'
import TournamentEditPage from '../pages/TournamentEditPage.vue'
import TournamentListPage from '../pages/TournamentListPage.vue'
import { useAuthStore } from '../stores/authStore'

const routes = [
  { path: '/', name: 'home', component: HomePage },
  { path: '/login', name: 'login', component: LoginPage },
  { path: '/register', name: 'register', component: RegisterPage },
  { path: '/tournaments', name: 'tournament-list', component: TournamentListPage },
  { path: '/tournaments/create', name: 'tournament-create', component: TournamentCreatePage, meta: { requiresAuth: true } },
  { path: '/tournaments/:id', name: 'tournament-detail', component: TournamentDetailPage, props: true },
  { path: '/tournaments/:id/edit', name: 'tournament-edit', component: TournamentEditPage, props: true, meta: { requiresAuth: true } },
  { path: '/teams/create', name: 'team-create', component: TeamCreatePage, meta: { requiresAuth: true } },
  { path: '/teams/my', name: 'my-teams', component: MyTeamsPage, meta: { requiresAuth: true } },
  { path: '/teams/:id', name: 'team-detail', component: TeamDetailPage, props: true, meta: { requiresAuth: true } },
  { path: '/my', name: 'my-page', component: MyPage, meta: { requiresAuth: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

router.beforeEach((to) => {
  const authStore = useAuthStore()

  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }

  return true
})

export default router
