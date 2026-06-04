import React, { useEffect, useState } from 'react'
import {
  Box, Paper, Typography, CircularProgress, Alert,
  TextField, InputAdornment, Grid, Chip,
} from '@mui/material'
import { Search } from '@mui/icons-material'
import { fetchUpcomingMatches, Match } from '../api'
import MatchRow from '../components/MatchRow'

const Matches: React.FC = () => {
  const [matches, setMatches] = useState<Match[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [search, setSearch] = useState('')
  const [selected, setSelected] = useState<Match | null>(null)

  useEffect(() => {
    fetchUpcomingMatches(14)
      .then(setMatches)
      .catch(e => setError(e.message))
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <Box sx={{ display: 'flex', justifyContent: 'center', pt: 8 }}><CircularProgress /></Box>
  if (error) return <Alert severity="error">{error}</Alert>

  const filtered = matches.filter(m =>
    [m.homeTeamName, m.awayTeamName, m.competition].some(s =>
      s.toLowerCase().includes(search.toLowerCase())
    )
  )

  return (
    <Box>
      <Typography variant="h5" fontWeight={700} sx={{ mb: 1 }}>Matches</Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>Upcoming fixtures across all tracked leagues</Typography>

      <TextField
        fullWidth
        size="small"
        placeholder="Search teams or leagues..."
        value={search}
        onChange={e => setSearch(e.target.value)}
        sx={{ mb: 3, maxWidth: 400 }}
        InputProps={{ startAdornment: <InputAdornment position="start"><Search fontSize="small" /></InputAdornment> }}
      />

      <Grid container spacing={2}>
        <Grid item xs={12} md={5}>
          <Paper sx={{ p: 2, borderRadius: 2 }}>
            <Typography variant="subtitle2" fontWeight={600} sx={{ mb: 1.5 }}>
              {filtered.length} matches
            </Typography>
            <Box sx={{ maxHeight: 600, overflowY: 'auto' }}>
              {filtered.map(m => (
                <MatchRow key={m.id} match={m} selected={selected?.id === m.id} onClick={() => setSelected(m)} />
              ))}
              {filtered.length === 0 && (
                <Typography color="text.secondary" sx={{ textAlign: 'center', mt: 4 }}>No matches found</Typography>
              )}
            </Box>
          </Paper>
        </Grid>
        <Grid item xs={12} md={7}>
          <Paper sx={{ p: 2.5, borderRadius: 2, minHeight: 300 }}>
            {!selected ? (
              <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: 200 }}>
                <Typography color="text.secondary">Select a match to see details</Typography>
              </Box>
            ) : (
              <Box>
                <Typography variant="h6" fontWeight={700} sx={{ mb: 0.5 }}>
                  {selected.homeTeamName} vs {selected.awayTeamName}
                </Typography>
                <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
                  {selected.competition} · {new Date(selected.matchDate).toLocaleDateString('en-GB', { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric', hour: '2-digit', minute: '2-digit' })}
                </Typography>
                <Chip label={selected.status} color={selected.status === 'FINISHED' ? 'default' : 'success'} size="small" />
              </Box>
            )}
          </Paper>
        </Grid>
      </Grid>
    </Box>
  )
}

export default Matches
