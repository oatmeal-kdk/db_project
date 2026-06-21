<template>
  <section class="page-stack">
    <div class="page-heading">
      <div>
        <p class="eyebrow">Tournaments</p>
        <h1>토너먼트 찾기</h1>
      </div>
      <RouterLink class="primary-button" to="/tournaments/create">새 토너먼트</RouterLink>
    </div>

    <div class="filter-panel">
      <label>
        <span>게임 종류</span>
        <select v-model="selectedGame">
          <option value="">전체 게임</option>
          <option v-for="game in games" :key="game.name" :value="game.name">{{ game.name }}</option>
        </select>
      </label>

      <label>
        <span>상태</span>
        <select v-model="selectedStatus">
          <option value="">전체 상태</option>
          <option value="RECRUITING">모집중</option>
          <option value="ONGOING">진행중</option>
          <option value="FINISHED">종료</option>
        </select>
      </label>

      <button class="secondary-button" type="button" @click="resetFilters">필터 초기화</button>
    </div>

    <div v-if="loading" class="state-panel">참가 가능한 대회를 불러오는 중입니다.</div>
    <div v-else-if="error" class="state-panel error">{{ error }}</div>
    <div v-else-if="tournaments.length === 0" class="state-panel">
      아직 등록된 토너먼트가 없습니다. 첫 대회를 만들어 보세요.
    </div>
    <div v-else-if="filteredTournaments.length === 0" class="state-panel">
      선택한 조건에 맞는 토너먼트가 없습니다.
    </div>

    <div v-else class="card-grid">
      <TournamentCard
        v-for="tournament in filteredTournaments"
        :key="tournament.id"
        :tournament="tournament"
      />
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { tournamentApi } from '../api/tournaments'
import TournamentCard from '../components/tournament/TournamentCard.vue'
import { GAME_OPTIONS } from '../constants/gameOptions'

const games = GAME_OPTIONS
const tournaments = ref([])
const selectedGame = ref('')
const selectedStatus = ref('')
const loading = ref(false)
const error = ref('')

const filteredTournaments = computed(() => {
  return tournaments.value.filter((tournament) => {
    const gameMatched = !selectedGame.value || tournament.game === selectedGame.value
    const statusMatched = !selectedStatus.value || tournament.status === selectedStatus.value
    return gameMatched && statusMatched
  })
})

const resetFilters = () => {
  selectedGame.value = ''
  selectedStatus.value = ''
}

const fetchTournaments = async () => {
  loading.value = true
  error.value = ''

  try {
    const { data } = await tournamentApi.findAll()
    tournaments.value = data
  } catch (err) {
    error.value = err.response?.data?.message || '토너먼트 목록을 불러오지 못했습니다.'
  } finally {
    loading.value = false
  }
}

onMounted(fetchTournaments)
</script>
