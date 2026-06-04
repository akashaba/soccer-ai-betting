import React, { useEffect, useState } from 'react'
import {
  Box, Paper, Typography, CircularProgress, Alert,
  Grid, Chip, Slider, Button,
} from '@mui/material'
import { fetchValueBets, ValueBet } from '../api'
import TopMarketsTable from '../components/TopMarketsTable'

const ValueBets: React.FC = () => {
  const [bets, setBets] = useState<ValueBet[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [minEdge, setMinEdge] = useState(0)

  const load = (edge: number) => {
    setLoading(true)
    fetchValueBets(edge)
      .then(setBets)
      .catch(e => setError(e.message))
      .finally(() => setLoading(false))
  }

  useEffect(() => { load(0) }, [])

  return (
    <Box>
      <Typography variant="h5" fontWeight={700} sx={{ mb: 1 }}>Value Bets</Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
        Markets where our model probability exceeds the bookmaker implied probability
      </Typography>

      <Paper sx={{ p: 2.5, borderRadius: 2, mb: 3 }}>
        <Typography variant="subtitle2" fontWeight={600} sx={{ mb: 2 }}>
          Minimum Edge Filter: {(minEdge * 100).toFixed(0)}%
        </Typography>
        <Slider
          value={minEdge * 100}
          onChange={(_, v) => setMinEdge((v as number) / 100)}
          onChangeCommitted={(_, v) => load((v as number) / 100)}
          min={0} max={30} step={1}
          marks={[{ value: 0, label: '0%' }, { value: 10, label: '10%' }, { value: 20, label: '20%' }, { value: 30, label: '30%' }]}
          sx={{ color: 'primary.main', maxWidth: 400 }}
        />
      </Paper>

      {loading ? (
        <Box sx={{ display: 'flex', justifyContent: 'center', pt: 4 }}><CircularProgress /></Box>
      ) : error ? (
        <Alert severity="error">{error}</Alert>
      ) : (
        <Paper sx={{ p: 2.5, borderRadius: 2 }}>
          <Typography variant="subtitle2" fontWeight={600} sx={{ mb: 2 }}>
            {bets.length} value bet{bets.length !== 1 ? 's' : ''} found
          </Typography>
          <TopMarketsTable markets={bets} />
        </Paper>
      )}
    </Box>
  )
}

export default ValueBets
