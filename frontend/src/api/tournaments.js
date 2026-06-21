import apiClient from './axios'

export const tournamentApi = {
  findAll() {
    return apiClient.get('/tournaments')
  },
  findById(id) {
    return apiClient.get(`/tournaments/${id}`)
  },
  create(payload) {
    return apiClient.post('/tournaments', payload)
  },
  update(id, payload) {
    return apiClient.put(`/tournaments/${id}`, payload)
  },
  delete(id) {
    return apiClient.delete(`/tournaments/${id}`)
  }
}
