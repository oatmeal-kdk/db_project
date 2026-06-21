<template>
  <section class="narrow-page">
    <div v-if="loading" class="state-panel">상세 정보를 불러오는 중입니다.</div>
    <div v-else-if="error" class="state-panel error">{{ error }}</div>

    <article v-else-if="tournament" class="detail-panel">
      <div class="page-heading">
        <div>
          <p class="eyebrow">{{ tournament.game }}</p>
          <h1>{{ tournament.title }}</h1>
        </div>
        <span class="status-badge">{{ statusText(tournament.status) }}</span>
      </div>

      <p class="detail-description">{{ tournament.description || '등록된 설명이 없습니다.' }}</p>

      <dl class="detail-list">
        <div>
          <dt>팀 인원</dt>
          <dd>{{ tournament.teamSize || 1 }}명</dd>
        </div>
        <div>
          <dt>참가 팀</dt>
          <dd>{{ entries.length }} / {{ tournament.maxTeams || tournament.maxParticipants }}팀</dd>
        </div>
        <div>
          <dt>시작 시간</dt>
          <dd>{{ formatDate(tournament.startTime) }}</dd>
        </div>
        <div>
          <dt>작성자</dt>
          <dd>{{ tournament.creatorNickname || '-' }}</dd>
        </div>
      </dl>

      <section class="content-section">
        <div class="section-heading">
          <h2>참가 팀</h2>
          <button
            v-if="authStore.isLoggedIn"
            class="primary-button"
            type="button"
            :disabled="entryLoading"
            @click="openEntryPanel"
          >
            내 팀으로 참가하기
          </button>
        </div>

        <div v-if="entryLoading" class="state-panel">참가 정보를 처리하는 중입니다.</div>
        <div v-else-if="entries.length === 0" class="state-panel">아직 참가한 팀이 없습니다.</div>
        <ul v-else class="member-list">
          <li v-for="entry in entries" :key="entry.id">
            <div>
              <strong>{{ entry.teamName }}</strong>
              <span>{{ entry.captainNickname }} · {{ entry.game }}</span>
            </div>
          </li>
        </ul>
      </section>

      <form v-if="showEntryPanel" class="inline-form" @submit.prevent="enterTournament">
        <label>
          <span>참가할 팀</span>
          <select v-model.number="selectedTeamId" required>
            <option value="" disabled>팀 선택</option>
            <option v-for="team in availableTeams" :key="team.id" :value="team.id">
              {{ team.name }} ({{ team.memberCount }}명)
            </option>
          </select>
        </label>
        <button class="primary-button" type="submit" :disabled="entryLoading || !selectedTeamId">참가 신청</button>
      </form>

      <p v-if="entryError" class="form-error">{{ entryError }}</p>

      <div class="button-row">
        <RouterLink class="secondary-button" to="/tournaments">목록</RouterLink>
        <RouterLink class="primary-button" :to="`/tournaments/${tournament.id}/edit`">수정</RouterLink>
      </div>
    </article>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { teamApi } from '../api/teamApi'
import { tournamentEntryApi } from '../api/tournamentEntryApi'
import { tournamentApi } from '../api/tournaments'
import { useAuthStore } from '../stores/authStore'

const props = defineProps({
  id: {
    type: String,
    required: true
  }
})

const authStore = useAuthStore()
const tournament = ref(null)
const entries = ref([])
const myTeams = ref([])
const selectedTeamId = ref('')
const showEntryPanel = ref(false)
const loading = ref(false)
const entryLoading = ref(false)
const error = ref('')
const entryError = ref('')

const availableTeams = computed(() => {
  if (!tournament.value) {
    return []
  }

  return myTeams.value.filter((team) => team.game === tournament.value.game)
})

const statusLabels = {
  RECRUITING: '모집중',
  ONGOING: '진행중',
  FINISHED: '종료'
}

const statusText = (status) => statusLabels[status] || status

const entryMessage = (err) => {
  const message = err.response?.data?.message || ''

  if (message.includes('Team size does not match')) {
    return '팀 인원이 토너먼트 참가 조건과 맞지 않습니다.'
  }
  if (message.includes('Team game does not match')) {
    return '팀 게임과 토너먼트 게임이 다릅니다.'
  }
  if (message.includes('already entered')) {
    return '이미 이 토너먼트에 참가한 팀입니다.'
  }
  if (message.includes('capacity exceeded')) {
    return '토너먼트 참가 정원이 가득 찼습니다.'
  }
  if (message.includes('Only the team captain')) {
    return '팀장만 참가 신청할 수 있습니다.'
  }

  return message || '토너먼트 참가에 실패했습니다.'
}

const formatDate = (value) => {
  if (!value) {
    return '-'
  }

  return new Intl.DateTimeFormat('ko-KR', {
    dateStyle: 'medium',
    timeStyle: 'short'
  }).format(new Date(value))
}

const loadEntries = async () => {
  const { data } = await tournamentEntryApi.findByTournament(props.id)
  entries.value = data
}

const loadTournament = async () => {
  loading.value = true
  error.value = ''

  try {
    const [{ data }] = await Promise.all([
      tournamentApi.findById(props.id),
      loadEntries()
    ])
    tournament.value = data
  } catch (err) {
    error.value = err.response?.data?.message || '토너먼트 정보를 불러오지 못했습니다.'
  } finally {
    loading.value = false
  }
}

const openEntryPanel = async () => {
  showEntryPanel.value = true
  entryLoading.value = true
  entryError.value = ''

  try {
    const { data } = await teamApi.findMyTeams()
    myTeams.value = data
    selectedTeamId.value = availableTeams.value[0]?.id || ''
    if (availableTeams.value.length === 0) {
      entryError.value = '이 토너먼트와 게임이 같은 내 팀이 없습니다.'
    }
  } catch (err) {
    entryError.value = err.response?.data?.message || '내 팀 목록을 불러오지 못했습니다.'
  } finally {
    entryLoading.value = false
  }
}

const enterTournament = async () => {
  entryLoading.value = true
  entryError.value = ''

  try {
    await tournamentEntryApi.enter(props.id, { teamId: selectedTeamId.value })
    await loadEntries()
    showEntryPanel.value = false
    selectedTeamId.value = ''
  } catch (err) {
    entryError.value = entryMessage(err)
  } finally {
    entryLoading.value = false
  }
}

onMounted(loadTournament)
</script>
