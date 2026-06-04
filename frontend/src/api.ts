import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 15000,
})

export default api

// ── Types ────────────────────────────────────────────────────────────────────

export interface DashboardData {
  bankroll: number
  totalRoi: number
  winRate: number
  totalProfit: number
  bankrollChange30d: number
  roiChange30d: number
  winRateChange30d: number
  profitChange30d: number
  upcomingMatches: Match[]
  topValueBets: ValueBet[]
  recentBets: Bet[]
}

export interface Match {
  id: number
  homeTeamName: string
  awayTeamName: string
  competition: string
  season?: string
  matchDate: string
  status: string
  homeScore?: number
  awayScore?: number
  result?: string
  prediction?: Prediction
  markets?: ValueBet[]
}

export interface Prediction {
  matchId: number
  homeWinProbability: number
  drawProbability: number
  awayWinProbability: number
  confidence: number
  modelVersion: string
}

export interface ValueBet {
  id: number
  matchId: number
  homeTeam: string
  awayTeam: string
  competition: string
  marketType: string
  selection: string
  modelProbability: number
  bookmakerOdds: number
  impliedProbability: number
  valueEdge: number
  confidence: number
}

export interface Bet {
  id: number
  matchId: number
  homeTeam: string
  awayTeam: string
  market: string
  selection: string
  stake: number
  odds: number
  result: string
  profit?: number
  placedAt: string
  settledAt?: string
}

// ── API calls ─────────────────────────────────────────────────────────────────

export const fetchDashboard = () =>
  api.get<DashboardData>('/dashboard').then(r => r.data)

export const fetchUpcomingMatches = (days = 7) =>
  api.get<Match[]>('/matches/upcoming', { params: { days } }).then(r => r.data)

export const fetchMatch = (id: number) =>
  api.get<Match>(`/matches/${id}`).then(r => r.data)

export const fetchValueBets = (minEdge = 0) =>
  api.get<ValueBet[]>('/value-bets', { params: { minEdge } }).then(r => r.data)

export const fetchBets = () =>
  api.get<Bet[]>('/bets').then(r => r.data)

export const placeBet = (req: {
  matchId: number
  market: string
  selection: string
  stake: number
  odds: number
}) => api.post<Bet>('/bets', req).then(r => r.data)

export const triggerPrediction = (matchId: number) =>
  api.post<Prediction>(`/predictions/${matchId}`).then(r => r.data)
