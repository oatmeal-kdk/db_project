<template>
  <section class="narrow-page">
    <div class="page-heading">
      <div>
        <p class="eyebrow">Create</p>
        <h1>토너먼트 개최</h1>
      </div>
    </div>

    <TournamentForm v-model="form" @submit="createTournament">
      <template #actions>
        <RouterLink class="secondary-button" to="/tournaments">취소</RouterLink>
        <button class="primary-button" type="submit" :disabled="loading">
          {{ loading ? '저장 중' : '저장' }}
        </button>
      </template>
    </TournamentForm>

    <p v-if="error" class="form-error">{{ error }}</p>
  </section>
</template>

<script setup>
import { reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { tournamentApi } from '../api/tournaments'
import TournamentForm from '../components/tournament/TournamentForm.vue'
import { defaultTeamSizeByGame } from '../constants/gameOptions'

const router = useRouter()
const loading = ref(false)
const error = ref('')
const form = reactive({
  title: '',
  game: '',
  description: '',
  teamSize: 1,
  maxTeams: 8,
  startTime: '',
  status: 'RECRUITING'
})

watch(
  () => form.game,
  (game) => {
    form.teamSize = defaultTeamSizeByGame[game] || 1
  }
)

const createTournament = async () => {
  loading.value = true
  error.value = ''

  try {
    const { data } = await tournamentApi.create({
      ...form,
      maxParticipants: form.teamSize * form.maxTeams,
      startTime: form.startTime ? `${form.startTime}:00` : null
    })
    router.push(`/tournaments/${data.id}`)
  } catch (err) {
    error.value = err.response?.data?.message || '토너먼트를 생성하지 못했습니다.'
  } finally {
    loading.value = false
  }
}
</script>
