<template>
  <section class="narrow-page">
    <div class="page-heading">
      <div>
        <p class="eyebrow">Account</p>
        <h1>내 계정</h1>
      </div>
    </div>

    <div class="detail-panel">
      <dl class="detail-list">
        <div>
          <dt>이메일</dt>
          <dd>{{ authStore.user?.email || '-' }}</dd>
        </div>
        <div>
          <dt>닉네임</dt>
          <dd>{{ authStore.user?.nickname || '-' }}</dd>
        </div>
        <div>
          <dt>권한</dt>
          <dd>{{ authStore.user?.role || '-' }}</dd>
        </div>
      </dl>

      <div class="button-row">
        <RouterLink class="primary-button" to="/teams/my">내 팀 보기</RouterLink>
        <RouterLink class="secondary-button" to="/tournaments">토너먼트</RouterLink>
        <button class="secondary-button" type="button" @click="logout">로그아웃</button>
      </div>
    </div>
  </section>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/authStore'

const router = useRouter()
const authStore = useAuthStore()

const logout = () => {
  authStore.logout()
  router.push('/login')
}
</script>
