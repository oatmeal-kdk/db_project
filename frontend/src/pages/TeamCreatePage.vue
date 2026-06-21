<template>
  <section class="narrow-page">
    <div class="page-heading">
      <div>
        <p class="eyebrow">Team</p>
        <h1>팀 만들기</h1>
      </div>
    </div>

    <form class="form-panel" @submit.prevent="createTeam">
      <label>
        <span>팀 이름</span>
        <input v-model="form.name" type="text" required maxlength="100" />
      </label>

      <label>
        <span>게임</span>
        <select v-model="form.game" required>
          <option value="" disabled>게임 선택</option>
          <option v-for="game in games" :key="game" :value="game">{{ game }}</option>
        </select>
      </label>

      <div class="form-actions">
        <RouterLink class="secondary-button" to="/teams/my">취소</RouterLink>
        <button class="primary-button" type="submit" :disabled="loading">
          {{ loading ? '생성 중' : '팀 생성' }}
        </button>
      </div>
    </form>

    <p v-if="error" class="form-error">{{ error }}</p>
  </section>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { teamApi } from '../api/teamApi'
import { GAME_OPTIONS } from '../constants/gameOptions'

const router = useRouter()
const loading = ref(false)
const error = ref('')
const games = GAME_OPTIONS.map((game) => game.name)
const form = reactive({
  name: '',
  game: ''
})

const createTeam = async () => {
  loading.value = true
  error.value = ''

  try {
    const { data } = await teamApi.create(form)
    router.push(`/teams/${data.id}`)
  } catch (err) {
    error.value = err.response?.data?.message || '팀을 생성하지 못했습니다.'
  } finally {
    loading.value = false
  }
}
</script>
