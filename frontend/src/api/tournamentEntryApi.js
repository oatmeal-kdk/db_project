import apiClient from './axios'

export const tournamentEntryApi = {
  enter(tournamentId, payload) {
    return apiClient.post(`/tournaments/${tournamentId}/entries`, payload)
  },
  cancel(tournamentId, teamId) {
    return apiClient.delete(`/tournaments/${tournamentId}/entries/${teamId}`)
  },
  findByTournament(tournamentId) {
    return apiClient.get(`/tournaments/${tournamentId}/entries`)
  }
}
