<template>
  <article class="tournament-card">
    <div class="card-topline">
      <span class="status-badge" :class="statusClass">{{ statusText }}</span>
      <span class="game-label">{{ tournament.game }}</span>
    </div>

    <h3>{{ tournament.title }}</h3>
    <p>{{ tournament.description || '등록된 설명이 없습니다.' }}</p>

    <dl class="card-meta">
      <div>
        <dt>팀 인원</dt>
        <dd>{{ tournament.teamSize || 1 }}명</dd>
      </div>
      <div>
        <dt>최대 팀</dt>
        <dd>{{ tournament.maxTeams || tournament.maxParticipants }}팀</dd>
      </div>
      <div>
        <dt>시작 시간</dt>
        <dd>{{ formattedStartTime }}</dd>
      </div>
    </dl>

    <RouterLink class="card-link" :to="`/tournaments/${tournament.id}`">상세 보기</RouterLink>
  </article>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  tournament: {
    type: Object,
    required: true
  }
})

const statusLabels = {
  RECRUITING: '모집중',
  ONGOING: '진행중',
  FINISHED: '종료'
}

const statusText = computed(() => statusLabels[props.tournament.status] || props.tournament.status)
const statusClass = computed(() => `status-${String(props.tournament.status || '').toLowerCase()}`)
const formattedStartTime = computed(() => {
  if (!props.tournament.startTime) {
    return '-'
  }

  return new Intl.DateTimeFormat('ko-KR', {
    dateStyle: 'medium',
    timeStyle: 'short'
  }).format(new Date(props.tournament.startTime))
})
</script>
