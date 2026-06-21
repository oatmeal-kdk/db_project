<template>
  <section class="auth-page">
    <form class="form-panel" @submit.prevent="login">
      <div class="page-heading">
        <div>
          <p class="eyebrow">Login</p>
          <h1>로그인</h1>
        </div>
      </div>

      <p v-if="registered" class="helper-copy">회원가입이 완료되었습니다. 같은 계정으로 로그인하세요.</p>

      <label>
        <span>이메일</span>
        <input v-model="form.email" type="email" required placeholder="user@test.com" />
      </label>
      <label>
        <span>비밀번호</span>
        <input v-model="form.password" type="password" required placeholder="password" />
      </label>

      <button class="primary-button full-button" type="submit" :disabled="loading">
        {{ loading ? '로그인 중...' : '로그인' }}
      </button>
      <p v-if="error" class="form-error">{{ error }}</p>
    </form>
  </section>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/authStore'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const loading = ref(false)
const error = ref('')
const registered = computed(() => route.query.registered === '1')
const form = reactive({
  email: '',
  password: ''
})

const login = async () => {
  loading.value = true
  error.value = ''

  try {
    await authStore.login(form)
    const redirect = route.query.redirect || '/tournaments'
    await router.push(String(redirect))
  } catch (err) {
    error.value = err.response?.data?.message || '로그인에 실패했습니다.'
  } finally {
    loading.value = false
  }
}
</script>
