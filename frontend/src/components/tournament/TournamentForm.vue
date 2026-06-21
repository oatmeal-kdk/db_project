<template>
  <form class="form-panel" @submit.prevent="$emit('submit')">
    <label>
      <span>제목</span>
      <input v-model="model.title" type="text" required maxlength="100" />
    </label>

    <label>
      <span>게임</span>
      <select v-model="model.game" required>
        <option value="" disabled>게임 선택</option>
        <option v-for="game in games" :key="game.name" :value="game.name">
          {{ game.name }}
        </option>
      </select>
    </label>

    <label>
      <span>설명</span>
      <textarea v-model="model.description" rows="5" />
    </label>

    <div class="form-grid">
      <label>
        <span>팀 인원</span>
        <input v-model.number="model.teamSize" type="number" required min="1" />
      </label>

      <label>
        <span>최대 팀 수</span>
        <input v-model.number="model.maxTeams" type="number" required min="1" />
      </label>
    </div>

    <div class="form-grid">
      <label>
        <span>시작 시간</span>
        <input v-model="model.startTime" type="datetime-local" required />
      </label>

      <label>
        <span>상태</span>
        <select v-model="model.status">
          <option value="RECRUITING">모집중</option>
          <option value="ONGOING">진행중</option>
          <option value="FINISHED">종료</option>
        </select>
      </label>
    </div>

    <div class="form-actions">
      <slot name="actions" />
    </div>
  </form>
</template>

<script setup>
import { GAME_OPTIONS } from '../../constants/gameOptions'

const games = GAME_OPTIONS

const model = defineModel({
  type: Object,
  required: true
})

defineEmits(['submit'])
</script>
