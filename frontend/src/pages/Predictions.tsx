import React, { useEffect, useState } from 'react'
import { Box, Paper, Typography, CircularProgress, Alert, Grid } from '@mui/material'
import { fetchUpcomingMatches, Match } from '../api'
import MatchRow from '../components/MatchRow'

const Predictions: React.FC = () => {
  const [matches, setMatches] = useState<Match[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [selected, setSelected] = useState<Match | null>(null)

  useEffect(() => {
    fetchUpcomingMatches(7).then(setMatches).catch(e => setError(e.message)).finally(() => setLoading(false))
  }, [])

  return (
    <Box>
      <Typography variant="h5" fontWeight={700} sx={{ mb: 1 }}>Predictions</Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
        AI-generated match outcome probabilities. Select a match and trigger a prediction.
      </Typography>

      {loading ? (
        <Box sx={{ display: 'flex', justifyContent: 'center', pt: 4 }}><CircularProgress /></Box>
      ) : error ? (
        <Alert severity="error">{error}</Alert>
      ) : (
        <Grid container spacing={2}>
          <Grid item xs={12} md={5}>
            <Paper sx={{ p: 2, borderRadius: 2 }}>
              <Typography variant="subtitle2" fontWeight={600} sx={{ mb: 1.5 }}>{matches.length} upcoming matches</Typography>
              {matches.map(m => (
                <MatchRow key={m.id} match={m} selected={selected?.id === m.id} onClick={() => setSelected(m)} />
              ))}
            </Paper>
          </Grid>
          <Grid item xs={12} md={7}>
            <Paper sx={{ p: 2.5, borderRadius: 2, minHeight: 300 }}>
              {!selected ? (
                <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: 200 }}>
                  <Typography color="text.secondary">Select a match to generate a prediction</Typography>
                </Box>
              ) : (
                <Box>
                  <Typography variant="h6" fontWeight={700}>{selected.homeTeamName} vs {selected.awayTeamName}</Typography>
                  <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>{selected.competition}</Typography>
                  {selected.prediction ? (
                    <Box>
                      <Typography>Home Win: {(selected.prediction.homeWinProbability * 100).toFixed(1)}%</Typography>
                      <Typography>Draw: {(selected.prediction.drawProbability * 100).toFixed(1)}%</Typography>
                      <Typography>Away Win: {(selected.prediction.awayWinProbability * 100).toFixed(1)}%</Typography>
                    </Box>
                  ) : (
                    <Typography color="text.secondary">No prediction — use POST /api/predictions/{selected.id} to generate</Typography>
                  )}
                </Box>
              )}
            </Paper>
          </Grid>
        </Grid>
      )}
    </Box>
  )
}

export default Predictions
