<template>
  <header class="app-header">
    <RouterLink class="brand" to="/">Game Tournament</RouterLink>

    <nav class="header-nav" aria-label="main navigation">
      <RouterLink to="/tournaments">토너먼트</RouterLink>
      <template v-if="authStore.isAuthenticated">
        <RouterLink to="/teams/create">팀 만들기</RouterLink>
        <RouterLink to="/teams/my">내 팀</RouterLink>
      </template>
    </nav>

    <div class="header-actions">
      <template v-if="authStore.isAuthenticated">
        <span class="user-chip">{{ authStore.nickname }}</span>
        <button class="text-button" type="button" @click="logout">로그아웃</button>
      </template>
      <template v-else>
        <RouterLink class="text-button" to="/login">로그인</RouterLink>
        <RouterLink class="primary-button" to="/register">회원가입</RouterLink>
      </template>
    </div>
  </header>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/authStore'

const router = useRouter()
const authStore = useAuthStore()

const logout = () => {
  authStore.logout()
  router.push('/login')
}
</script>
