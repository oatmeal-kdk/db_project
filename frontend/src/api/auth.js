import apiClient from './axios'

export const authApi = {
  register(payload) {
    return apiClient.post('/auth/register', payload)
  },
  login(payload) {
    return apiClient.post('/auth/login', payload)
  },
  me() {
    return apiClient.get('/auth/me')
  }
}
