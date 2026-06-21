import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { authApi } from '../api/auth'

const ACCESS_TOKEN_KEY = 'accessToken'
const USER_KEY = 'user'

const readUser = () => {
  const raw = localStorage.getItem(USER_KEY)
  if (!raw) {
    return null
  }

  try {
    return JSON.parse(raw)
  } catch {
    return null
  }
}

export const useAuthStore = defineStore('auth', () => {
  const accessToken = ref(localStorage.getItem(ACCESS_TOKEN_KEY) || '')
  const user = ref(readUser())
  const initialized = ref(false)

  const isAuthenticated = computed(() => Boolean(accessToken.value && user.value?.id))
  const isLoggedIn = isAuthenticated
  const currentUserId = computed(() => user.value?.id || '')
  const nickname = computed(() => user.value?.nickname || '')

  const persistSession = (sessionToken, sessionUser) => {
    accessToken.value = sessionToken || ''
    user.value = sessionUser || null

    if (accessToken.value) {
      localStorage.setItem(ACCESS_TOKEN_KEY, accessToken.value)
    } else {
      localStorage.removeItem(ACCESS_TOKEN_KEY)
    }

    if (user.value) {
      localStorage.setItem(USER_KEY, JSON.stringify(user.value))
    } else {
      localStorage.removeItem(USER_KEY)
    }
  }

  const login = async (payload) => {
    const { data } = await authApi.login(payload)
    persistSession(data.accessToken, data.user)
    return data
  }

  const fetchMe = async () => {
    const { data } = await authApi.me()
    persistSession(accessToken.value, data)
    return data
  }

  const initialize = async () => {
    if (initialized.value) {
      return
    }

    initialized.value = true

    if (!accessToken.value) {
      persistSession('', null)
      return
    }

    if (!user.value) {
      const storedUser = readUser()
      if (storedUser) {
        user.value = storedUser
      }
    }

    try {
      await fetchMe()
    } catch {
      logout()
    }
  }

  const logout = () => {
    persistSession('', null)
  }

  return {
    accessToken,
    user,
    initialized,
    isAuthenticated,
    isLoggedIn,
    currentUserId,
    nickname,
    login,
    logout,
    fetchMe,
    initialize
  }
})
