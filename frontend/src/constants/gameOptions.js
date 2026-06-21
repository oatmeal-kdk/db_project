export const GAME_OPTIONS = [
  { name: 'League of Legends', teamSize: 5 },
  { name: 'Valorant', teamSize: 5 },
  { name: 'FC Online', teamSize: 1 },
  { name: 'StarCraft', teamSize: 1 },
  { name: 'Eternal Return', teamSize: 2 },
  { name: 'Overwatch', teamSize: 5 }
]

export const defaultTeamSizeByGame = GAME_OPTIONS.reduce((acc, game) => {
  acc[game.name] = game.teamSize
  return acc
}, {})
