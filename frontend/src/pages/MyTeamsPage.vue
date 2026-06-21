<template>
  <section class="page-stack">
    <div class="page-heading">
      <div>
        <p class="eyebrow">Teams</p>
        <h1>내 팀</h1>
      </div>
      <RouterLink class="primary-button" to="/teams/create">팀 만들기</RouterLink>
    </div>

    <div v-if="loading" class="state-panel">팀 목록을 불러오는 중입니다.</div>
    <div v-else-if="error" class="state-panel error">{{ error }}</div>
    <div v-else-if="teams.length === 0" class="state-panel">소속된 팀이 없습니다.</div>

    <div v-else class="card-grid">
      <article v-for="team in teams" :key="team.id" class="tournament-card">
        <div class="card-topline">
          <span class="game-label">{{ team.game }}</span>
          <span class="status-badge">{{ team.memberCount }}명</span>
        </div>

        <h3>{{ team.name }}</h3>
        <dl class="card-meta">
          <div>
            <dt>게임</dt>
            <dd>{{ team.game }}</dd>
          </div>
          <div>
            <dt>팀장</dt>
            <dd>{{ team.captainNickname || '-' }}</dd>
          </div>
          <div>
            <dt>멤버</dt>
            <dd>{{ team.memberCount }}명</dd>
          </div>
        </dl>

        <RouterLink class="card-link" :to="`/teams/${team.id}`">상세 보기</RouterLink>
      </article>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { teamApi } from '../api/teamApi'

const teams = ref([])
const loading = ref(false)
const error = ref('')

onMounted(async () => {
  loading.value = true
  error.value = ''

  try {
    const { data } = await teamApi.findMyTeams()
    teams.value = data
  } catch (err) {
    error.value = err.response?.data?.message || '팀 목록을 불러오지 못했습니다.'
  } finally {
    loading.value = false
  }
})
</script>
