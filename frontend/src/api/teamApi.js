import apiClient from './axios'

export const teamApi = {
  create(payload) {
    return apiClient.post('/teams', payload)
  },
  findMyTeams() {
    return apiClient.get('/teams/my')
  },
  findById(teamId) {
    return apiClient.get(`/teams/${teamId}`)
  },
  addMember(teamId, payload) {
    return apiClient.post(`/teams/${teamId}/members`, payload)
  },
  removeMember(teamId, userId) {
    return apiClient.delete(`/teams/${teamId}/members/${userId}`)
  },
  delete(teamId) {
    return apiClient.delete(`/teams/${teamId}`)
  }
}
