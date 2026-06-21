<template>
  <section class="auth-page">
    <form class="form-panel" @submit.prevent="register">
      <div class="page-heading">
        <div>
          <p class="eyebrow">Register</p>
          <h1>회원가입</h1>
        </div>
      </div>

      <label>
        <span>이메일</span>
        <input v-model="form.email" type="email" required placeholder="user@test.com" />
      </label>
      <label>
        <span>비밀번호</span>
        <input v-model="form.password" type="password" required minlength="8" placeholder="8자 이상" />
      </label>
      <label>
        <span>닉네임</span>
        <input v-model="form.nickname" type="text" required maxlength="50" placeholder="대회에서 표시될 이름" />
      </label>

      <button class="primary-button full-button" type="submit" :disabled="loading">
        {{ loading ? '회원가입 중...' : '회원가입' }}
      </button>
      <p v-if="error" class="form-error">{{ error }}</p>
    </form>
  </section>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from '../api/auth'
import { useAuthStore } from '../stores/authStore'

const router = useRouter()
const authStore = useAuthStore()
const loading = ref(false)
const error = ref('')
const form = reactive({
  email: '',
  password: '',
  nickname: ''
})

const register = async () => {
  loading.value = true
  error.value = ''

  try {
    await authApi.register(form)
    await authStore.login({ email: form.email, password: form.password })
    await router.push('/tournaments')
  } catch (err) {
    error.value = err.response?.data?.message || '회원가입에 실패했습니다.'
  } finally {
    loading.value = false
  }
}
</script>
