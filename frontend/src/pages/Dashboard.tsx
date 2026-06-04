import React, { useEffect, useState } from 'react'
import {
  Box, Grid, Paper, Typography, Chip, CircularProgress,
  Alert, Divider, Button, useTheme,
} from '@mui/material'
import {
  AccountBalance as BankrollIcon,
  TrendingUp as RoiIcon,
  EmojiEvents as WinIcon,
  Paid as ProfitIcon,
} from '@mui/icons-material'
import { fetchDashboard, fetchMatch, DashboardData, Match, ValueBet } from '../api'
import StatCard from '../components/StatCard'
import MatchRow from '../components/MatchRow'
import PredictionGauges from '../components/PredictionGauges'
import TopMarketsTable from '../components/TopMarketsTable'

const Dashboard: React.FC = () => {
  const theme = useTheme()
  const [data, setData] = useState<DashboardData | null>(null)
  const [selectedMatch, setSelectedMatch] = useState<Match | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    fetchDashboard()
      .then(d => {
        setData(d)
        if (d.upcomingMatches.length > 0) {
          fetchMatch(d.upcomingMatches[0].id).then(setSelectedMatch).catch(() => setSelectedMatch(d.upcomingMatches[0]))
        }
      })
      .catch(e => setError(e.message || 'Failed to load dashboard'))
      .finally(() => setLoading(false))
  }, [])

  const handleSelectMatch = (m: Match) => {
    fetchMatch(m.id).then(setSelectedMatch).catch(() => setSelectedMatch(m))
  }

  if (loading) return (
    <Box sx={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '60vh' }}>
      <CircularProgress color="primary" />
    </Box>
  )

  if (error) return (
    <Alert severity="error" sx={{ mt: 2 }}>
      {error} — Make sure the backend is running.
    </Alert>
  )

  const d = data!

  return (
    <Box>
      {/* Header */}
      <Box sx={{ mb: 3 }}>
        <Typography variant="h5" fontWeight={700}>Dashboard</Typography>
        <Typography variant="body2" color="text.secondary">
          Welcome back, John. Here's your betting performance.
        </Typography>
      </Box>

      {/* Stat cards */}
      <Grid container spacing={2} sx={{ mb: 3 }}>
        <Grid item xs={12} sm={6} md={3}>
          <StatCard
            title="Bankroll"
            value={`$${Number(d.bankroll).toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`}
            change={d.bankrollChange30d ?? 0}
            icon={<BankrollIcon sx={{ fontSize: 18 }} />}
          />
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <StatCard
            title="Total ROI"
            value={`${Number(d.totalRoi).toFixed(2)}%`}
            change={d.roiChange30d ?? 0}
            icon={<RoiIcon sx={{ fontSize: 18 }} />}
            color={theme.palette.primary.main}
          />
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <StatCard
            title="Win Rate"
            value={`${Number(d.winRate).toFixed(1)}%`}
            change={d.winRateChange30d ?? 0}
            icon={<WinIcon sx={{ fontSize: 18 }} />}
            color={theme.palette.warning.main}
          />
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <StatCard
            title="Profit"
            value={`$${Number(d.totalProfit).toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`}
            change={d.profitChange30d ?? 0}
            icon={<ProfitIcon sx={{ fontSize: 18 }} />}
            color={Number(d.totalProfit) >= 0 ? theme.palette.success.main : theme.palette.error.main}
          />
        </Grid>
      </Grid>

      {/* Main content: 3-column layout */}
      <Grid container spacing={2}>
        {/* Left: Upcoming Matches */}
        <Grid item xs={12} md={3}>
          <Paper sx={{ p: 2, borderRadius: 2, height: '100%' }}>
            <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 1.5 }}>
              <Typography variant="subtitle2" fontWeight={600}>Upcoming Matches</Typography>
              <Chip label="All Leagues" size="small" variant="outlined" sx={{ fontSize: '0.68rem' }} />
            </Box>
            <Box sx={{ maxHeight: 500, overflowY: 'auto' }}>
              {d.upcomingMatches.length === 0 ? (
                <Typography variant="body2" color="text.secondary" sx={{ textAlign: 'center', mt: 4 }}>
                  No upcoming matches
                </Typography>
              ) : (
                d.upcomingMatches.map(m => (
                  <MatchRow
                    key={m.id}
                    match={m}
                    selected={selectedMatch?.id === m.id}
                    onClick={() => handleSelectMatch(m)}
                  />
                ))
              )}
            </Box>
          </Paper>
        </Grid>

        {/* Center: Match Detail */}
        <Grid item xs={12} md={6}>
          <Paper sx={{ p: 2.5, borderRadius: 2, minHeight: 400 }}>
            {!selectedMatch ? (
              <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: 300 }}>
                <Typography color="text.secondary">Select a match to view details</Typography>
              </Box>
            ) : (
              <>
                {/* Teams */}
                <Box sx={{ textAlign: 'center', mb: 3 }}>
                  <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mb: 1 }}>
                    {selectedMatch.competition}
                  </Typography>
                  <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 3 }}>
                    <Box sx={{ textAlign: 'center', flex: 1 }}>
                      <Box sx={{
                        width: 56, height: 56, borderRadius: '50%',
                        bgcolor: 'rgba(0,230,118,0.12)',
                        display: 'flex', alignItems: 'center', justifyContent: 'center',
                        mx: 'auto', mb: 1,
                      }}>
                        <Typography fontWeight={700} color="primary" sx={{ fontSize: '1.1rem' }}>
                          {selectedMatch.homeTeamName.slice(0, 3).toUpperCase()}
                        </Typography>
                      </Box>
                      <Typography fontWeight={700}>{selectedMatch.homeTeamName}</Typography>
                      <Typography variant="caption" color="text.secondary">Home</Typography>
                    </Box>

                    <Box sx={{ textAlign: 'center' }}>
                      {selectedMatch.homeScore != null ? (
                        <Typography variant="h4" fontWeight={700} color="primary">
                          {selectedMatch.homeScore} – {selectedMatch.awayScore}
                        </Typography>
                      ) : (
                        <Typography variant="h6" color="text.secondary">vs</Typography>
                      )}
                      <Typography variant="caption" color="text.secondary">
                        {new Date(selectedMatch.matchDate).toLocaleDateString('en-GB', {
                          weekday: 'short', month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit',
                        })}
                      </Typography>
                    </Box>

                    <Box sx={{ textAlign: 'center', flex: 1 }}>
                      <Box sx={{
                        width: 56, height: 56, borderRadius: '50%',
                        bgcolor: 'rgba(244,67,54,0.12)',
                        display: 'flex', alignItems: 'center', justifyContent: 'center',
                        mx: 'auto', mb: 1,
                      }}>
                        <Typography fontWeight={700} color="error" sx={{ fontSize: '1.1rem' }}>
                          {selectedMatch.awayTeamName.slice(0, 3).toUpperCase()}
                        </Typography>
                      </Box>
                      <Typography fontWeight={700}>{selectedMatch.awayTeamName}</Typography>
                      <Typography variant="caption" color="text.secondary">Away</Typography>
                    </Box>
                  </Box>
                </Box>

                <Divider sx={{ mb: 2 }} />

                {/* Predictions */}
                {selectedMatch.prediction ? (
                  <PredictionGauges
                    homeWin={selectedMatch.prediction.homeWinProbability}
                    draw={selectedMatch.prediction.drawProbability}
                    awayWin={selectedMatch.prediction.awayWinProbability}
                    homeTeam={selectedMatch.homeTeamName}
                    awayTeam={selectedMatch.awayTeamName}
                  />
                ) : (
                  <Box sx={{ textAlign: 'center', py: 2 }}>
                    <Typography color="text.secondary" variant="body2">No prediction available</Typography>
                  </Box>
                )}

                <Divider sx={{ my: 2 }} />

                {/* Top markets */}
                <TopMarketsTable markets={selectedMatch.markets || []} />
              </>
            )}
          </Paper>
        </Grid>

        {/* Right: Bet Slip + Value Bets + Recent Bets */}
        <Grid item xs={12} md={3}>
          <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
            {/* Value Bets */}
            <Paper sx={{ p: 2, borderRadius: 2 }}>
              <Typography variant="subtitle2" fontWeight={600} sx={{ mb: 1.5 }}>
                Top Value Bets
              </Typography>
              {d.topValueBets.length === 0 ? (
                <Typography variant="body2" color="text.secondary" sx={{ textAlign: 'center', py: 1 }}>
                  No value bets found
                </Typography>
              ) : (
                d.topValueBets.slice(0, 4).map(vb => (
                  <Box key={vb.id} sx={{
                    p: 1.25, mb: 0.75, borderRadius: 1.5,
                    bgcolor: 'rgba(255,255,255,0.03)',
                    border: '1px solid rgba(255,255,255,0.06)',
                  }}>
                    <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 0.5 }}>
                      <Typography variant="caption" fontWeight={600} noWrap sx={{ flex: 1 }}>
                        {vb.homeTeam} vs {vb.awayTeam}
                      </Typography>
                      <Chip
                        label={`+${(Number(vb.valueEdge) * 100).toFixed(1)}%`}
                        size="small"
                        color="success"
                        sx={{ fontSize: '0.65rem', height: 18 }}
                      />
                    </Box>
                    <Typography variant="caption" color="text.secondary">
                      {vb.marketType}: {vb.selection} @ {Number(vb.bookmakerOdds).toFixed(2)}
                    </Typography>
                  </Box>
                ))
              )}
            </Paper>

            {/* Recent Bets */}
            <Paper sx={{ p: 2, borderRadius: 2 }}>
              <Typography variant="subtitle2" fontWeight={600} sx={{ mb: 1.5 }}>
                Recent Bets
              </Typography>
              {d.recentBets.length === 0 ? (
                <Typography variant="body2" color="text.secondary" sx={{ textAlign: 'center', py: 1 }}>
                  No bets yet
                </Typography>
              ) : (
                d.recentBets.map(bet => {
                  const resultColor = bet.result === 'WIN'
                    ? 'success.main'
                    : bet.result === 'LOSS'
                    ? 'error.main'
                    : 'text.secondary'
                  return (
                    <Box key={bet.id} sx={{
                      p: 1.25, mb: 0.75, borderRadius: 1.5,
                      bgcolor: 'rgba(255,255,255,0.03)',
                      border: '1px solid rgba(255,255,255,0.06)',
                      display: 'flex', justifyContent: 'space-between', alignItems: 'center',
                    }}>
                      <Box>
                        <Typography variant="caption" fontWeight={600} noWrap>
                          {bet.homeTeam} vs {bet.awayTeam}
                        </Typography>
                        <Typography variant="caption" color="text.secondary" sx={{ display: 'block' }}>
                          {bet.market}: {bet.selection}
                        </Typography>
                      </Box>
                      <Box sx={{ textAlign: 'right' }}>
                        <Typography variant="caption" sx={{ color: resultColor, fontWeight: 700, display: 'block' }}>
                          {bet.result}
                        </Typography>
                        <Typography variant="caption" color="text.secondary">
                          ${Number(bet.stake).toFixed(2)}
                        </Typography>
                      </Box>
                    </Box>
                  )
                })
              )}
            </Paper>
          </Box>
        </Grid>
      </Grid>
    </Box>
  )
}

export default Dashboard
