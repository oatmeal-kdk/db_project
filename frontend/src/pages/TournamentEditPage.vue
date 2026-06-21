<template>
  <section class="narrow-page">
    <div class="page-heading">
      <div>
        <p class="eyebrow">Edit</p>
        <h1>토너먼트 수정</h1>
      </div>
    </div>

    <div v-if="loadingInitial" class="state-panel">수정 정보를 불러오는 중입니다.</div>
    <div v-else-if="initialError" class="state-panel error">{{ initialError }}</div>

    <TournamentForm v-else v-model="form" @submit="updateTournament">
      <template #actions>
        <RouterLink class="secondary-button" :to="`/tournaments/${id}`">취소</RouterLink>
        <button class="primary-button" type="submit" :disabled="saving">
          {{ saving ? '저장 중' : '저장' }}
        </button>
      </template>
    </TournamentForm>

    <p v-if="saveError" class="form-error">{{ saveError }}</p>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { tournamentApi } from '../api/tournaments'
import TournamentForm from '../components/tournament/TournamentForm.vue'
import { defaultTeamSizeByGame } from '../constants/gameOptions'

const props = defineProps({
  id: {
    type: String,
    required: true
  }
})

const router = useRouter()
const loadingInitial = ref(false)
const saving = ref(false)
const initialError = ref('')
const saveError = ref('')
const initializing = ref(false)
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
    if (!initializing.value) {
      form.teamSize = defaultTeamSizeByGame[game] || 1
    }
  }
)

const toInputDateTime = (value) => {
  if (!value) {
    return ''
  }

  return value.slice(0, 16)
}

onMounted(async () => {
  loadingInitial.value = true
  initialError.value = ''
  initializing.value = true

  try {
    const { data } = await tournamentApi.findById(props.id)
    form.title = data.title
    form.game = data.game
    form.description = data.description || ''
    form.teamSize = data.teamSize || defaultTeamSizeByGame[data.game] || 1
    form.maxTeams = data.maxTeams || data.maxParticipants || 8
    form.startTime = toInputDateTime(data.startTime)
    form.status = data.status
  } catch (err) {
    initialError.value = err.response?.data?.message || '토너먼트 정보를 불러오지 못했습니다.'
  } finally {
    initializing.value = false
    loadingInitial.value = false
  }
})

const updateTournament = async () => {
  saving.value = true
  saveError.value = ''

  try {
    await tournamentApi.update(props.id, {
      ...form,
      maxParticipants: form.teamSize * form.maxTeams,
      startTime: form.startTime ? `${form.startTime}:00` : null
    })
    router.push(`/tournaments/${props.id}`)
  } catch (err) {
    saveError.value = err.response?.data?.message || '토너먼트를 수정하지 못했습니다.'
  } finally {
    saving.value = false
  }
}
</script>
