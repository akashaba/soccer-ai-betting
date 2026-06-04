import React, { useEffect, useState } from 'react'
import {
  Box, Paper, Typography, Chip, CircularProgress,
  Alert, Table, TableBody, TableCell, TableContainer,
  TableHead, TableRow, useTheme,
} from '@mui/material'
import { fetchBets, Bet } from '../api'

const BetHistory: React.FC = () => {
  const theme = useTheme()
  const [bets, setBets] = useState<Bet[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    fetchBets()
      .then(setBets)
      .catch(e => setError(e.message))
      .finally(() => setLoading(false))
  }, [])

  const resultChip = (result: string) => {
    const map: Record<string, 'success' | 'error' | 'default' | 'warning'> = {
      WIN: 'success', LOSS: 'error', PENDING: 'warning', VOID: 'default',
    }
    return <Chip label={result} color={map[result] || 'default'} size="small" sx={{ fontWeight: 700, fontSize: '0.68rem' }} />
  }

  return (
    <Box>
      <Typography variant="h5" fontWeight={700} sx={{ mb: 1 }}>Bet History</Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>All placed bets</Typography>

      {loading ? (
        <Box sx={{ display: 'flex', justifyContent: 'center', pt: 4 }}><CircularProgress /></Box>
      ) : error ? (
        <Alert severity="error">{error}</Alert>
      ) : (
        <Paper sx={{ borderRadius: 2, overflow: 'hidden' }}>
          <TableContainer>
            <Table>
              <TableHead>
                <TableRow sx={{ bgcolor: 'rgba(255,255,255,0.03)' }}>
                  {['Match', 'Market', 'Selection', 'Odds', 'Stake', 'Result', 'P/L', 'Date'].map(h => (
                    <TableCell key={h} sx={{ color: 'text.secondary', fontWeight: 600, fontSize: '0.78rem', borderColor: 'divider' }}>
                      {h}
                    </TableCell>
                  ))}
                </TableRow>
              </TableHead>
              <TableBody>
                {bets.length === 0 && (
                  <TableRow>
                    <TableCell colSpan={8} sx={{ textAlign: 'center', color: 'text.secondary', py: 4, borderColor: 'divider' }}>
                      No bets placed yet
                    </TableCell>
                  </TableRow>
                )}
                {bets.map(b => (
                  <TableRow key={b.id} sx={{ '&:last-child td': { border: 0 }, '&:hover': { bgcolor: 'rgba(255,255,255,0.02)' } }}>
                    <TableCell sx={{ borderColor: 'divider', fontSize: '0.82rem' }}>
                      {b.homeTeam} vs {b.awayTeam}
                    </TableCell>
                    <TableCell sx={{ borderColor: 'divider', fontSize: '0.82rem' }}>{b.market}</TableCell>
                    <TableCell sx={{ borderColor: 'divider', fontSize: '0.82rem' }}>{b.selection}</TableCell>
                    <TableCell sx={{ borderColor: 'divider', fontWeight: 700 }}>{Number(b.odds).toFixed(2)}</TableCell>
                    <TableCell sx={{ borderColor: 'divider' }}>${Number(b.stake).toFixed(2)}</TableCell>
                    <TableCell sx={{ borderColor: 'divider' }}>{resultChip(b.result)}</TableCell>
                    <TableCell sx={{
                      borderColor: 'divider', fontWeight: 700,
                      color: b.profit != null && Number(b.profit) >= 0 ? theme.palette.success.main : theme.palette.error.main,
                    }}>
                      {b.profit != null ? `${Number(b.profit) >= 0 ? '+' : ''}$${Number(b.profit).toFixed(2)}` : '—'}
                    </TableCell>
                    <TableCell sx={{ borderColor: 'divider', color: 'text.secondary', fontSize: '0.78rem' }}>
                      {new Date(b.placedAt).toLocaleDateString()}
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        </Paper>
      )}
    </Box>
  )
}

export default BetHistory
