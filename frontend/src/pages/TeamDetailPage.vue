<template>
  <section class="narrow-page">
    <div v-if="loading" class="state-panel">팀 정보를 불러오는 중입니다.</div>
    <div v-else-if="error" class="state-panel error">{{ error }}</div>

    <article v-else-if="team" class="detail-panel">
      <div class="page-heading">
        <div>
          <p class="eyebrow">{{ team.game }}</p>
          <h1>{{ team.name }}</h1>
        </div>
        <span class="status-badge">{{ team.memberCount }}명</span>
      </div>

      <dl class="detail-list">
        <div>
          <dt>게임</dt>
          <dd>{{ team.game }}</dd>
        </div>
        <div>
          <dt>팀장</dt>
          <dd>{{ team.captainNickname || '-' }}</dd>
        </div>
        <div>
          <dt>생성일</dt>
          <dd>{{ formatDate(team.createdAt) }}</dd>
        </div>
      </dl>

      <section class="content-section">
        <h2>팀원</h2>
        <div v-if="team.members.length === 0" class="state-panel">팀원이 없습니다.</div>
        <ul v-else class="member-list">
          <li v-for="member in team.members" :key="member.id">
            <div>
              <strong>{{ member.nickname }}</strong>
              <span>{{ member.role }}</span>
            </div>
            <button
              v-if="isCaptain && member.userId !== team.captainId"
              class="text-button danger"
              type="button"
              :disabled="memberLoading"
              @click="removeMember(member.userId)"
            >
              삭제
            </button>
          </li>
        </ul>
      </section>

      <form v-if="isCaptain" class="inline-form" @submit.prevent="addMember">
        <label>
          <span>팀원 이메일</span>
          <input v-model="memberEmail" type="email" required placeholder="user@test.com" />
        </label>
        <button class="primary-button" type="submit" :disabled="memberLoading">
          {{ memberLoading ? '처리 중' : '팀원 추가' }}
        </button>
      </form>

      <p v-if="memberError" class="form-error">{{ memberError }}</p>

      <div class="button-row">
        <RouterLink class="secondary-button" to="/teams/my">내 팀</RouterLink>
        <button v-if="isCaptain" class="secondary-button" type="button" :disabled="deleting" @click="deleteTeam">
          {{ deleting ? '삭제 중' : '팀 삭제' }}
        </button>
      </div>
    </article>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { teamApi } from '../api/teamApi'
import { useAuthStore } from '../stores/authStore'

const props = defineProps({
  id: {
    type: String,
    required: true
  }
})

const router = useRouter()
const authStore = useAuthStore()
const team = ref(null)
const loading = ref(false)
const error = ref('')
const memberEmail = ref('')
const memberLoading = ref(false)
const memberError = ref('')
const deleting = ref(false)

const isCaptain = computed(() => team.value?.captainId === authStore.user?.id)

const formatDate = (value) => {
  if (!value) {
    return '-'
  }

  return new Intl.DateTimeFormat('ko-KR', {
    dateStyle: 'medium',
    timeStyle: 'short'
  }).format(new Date(value))
}

const loadTeam = async () => {
  loading.value = true
  error.value = ''

  try {
    const { data } = await teamApi.findById(props.id)
    team.value = data
  } catch (err) {
    error.value = err.response?.data?.message || '팀 정보를 불러오지 못했습니다.'
  } finally {
    loading.value = false
  }
}

const addMember = async () => {
  memberLoading.value = true
  memberError.value = ''

  try {
    const { data } = await teamApi.addMember(props.id, { email: memberEmail.value })
    team.value = data
    memberEmail.value = ''
  } catch (err) {
    memberError.value = err.response?.data?.message || '팀원을 추가하지 못했습니다.'
  } finally {
    memberLoading.value = false
  }
}

const removeMember = async (userId) => {
  memberLoading.value = true
  memberError.value = ''

  try {
    const { data } = await teamApi.removeMember(props.id, userId)
    team.value = data
  } catch (err) {
    memberError.value = err.response?.data?.message || '팀원을 삭제하지 못했습니다.'
  } finally {
    memberLoading.value = false
  }
}

const deleteTeam = async () => {
  deleting.value = true
  memberError.value = ''

  try {
    await teamApi.delete(props.id)
    router.push('/teams/my')
  } catch (err) {
    memberError.value = err.response?.data?.message || '팀을 삭제하지 못했습니다.'
  } finally {
    deleting.value = false
  }
}

onMounted(loadTeam)
</script>
