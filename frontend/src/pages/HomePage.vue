<template>
  <section class="home-layout">
    <div class="home-copy">
      <p class="eyebrow">Tournament Hub</p>
      <h1>팀을 만들고, 대회에 참가하고,<br /><span class="nowrap">승부를 기록하세요.</span></h1>

      <div class="home-highlights" aria-label="service summary">
        <div>
          <strong>{{ recruitingCount }}</strong>
          <span>모집 중</span>
        </div>
        <div>
          <strong>Team</strong>
          <span>단위 참가</span>
        </div>
        <div>
          <strong>5v5</strong>
          <span>팀 게임 지원</span>
        </div>
      </div>

      <div class="home-flow">
        <span>팀 생성</span>
        <span>팀원 구성</span>
        <span>토너먼트 참가</span>
      </div>

      <div class="button-row">
        <RouterLink class="primary-button" to="/tournaments">대회 둘러보기</RouterLink>
        <RouterLink class="secondary-button" to="/teams/create">팀 만들기</RouterLink>
      </div>
    </div>

    <section class="home-board">
      <div class="score-line">
        <span>모집 중인 토너먼트</span>
        <strong>{{ recruitingCount }} Open</strong>
      </div>

      <div v-if="recruitingTournaments.length > 0" class="featured-list">
        <RouterLink
          v-for="tournament in recruitingTournaments.slice(0, 4)"
          :key="tournament.id"
          class="featured-mini-card"
          :to="`/tournaments/${tournament.id}`"
        >
          <span class="game-label">{{ tournament.game }}</span>
          <strong>{{ tournament.title }}</strong>
          <small>{{ tournament.teamSize || 1 }}명 팀 · 최대 {{ tournament.maxTeams || tournament.maxParticipants }}팀</small>
        </RouterLink>
      </div>

      <div v-else class="featured-tournament">
        <h2>지금 모집 중인 대회가 없습니다.</h2>
        <p>새 토너먼트를 열고 팀 참가를 받아보세요.</p>
        <RouterLink class="primary-button" to="/tournaments/create">토너먼트 만들기</RouterLink>
      </div>
    </section>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { tournamentApi } from '../api/tournaments'

const tournaments = ref([])

const recruitingTournaments = computed(() => {
  return tournaments.value.filter((tournament) => tournament.status === 'RECRUITING')
})

const recruitingCount = computed(() => recruitingTournaments.value.length)

onMounted(async () => {
  try {
    const { data } = await tournamentApi.findAll()
    tournaments.value = data
  } catch {
    tournaments.value = []
  }
})
</script>
