import React from 'react'
import { Box, Typography, Chip, useTheme } from '@mui/material'
import { AccessTime } from '@mui/icons-material'
import { Match } from '../api'

interface Props {
  match: Match
  selected: boolean
  onClick: () => void
}

const formColor = (r: string, theme: any) => {
  if (r === 'W') return { bgcolor: theme.palette.success.main, color: '#0a0f1e' }
  if (r === 'L') return { bgcolor: theme.palette.error.main, color: '#fff' }
  return { bgcolor: '#546e7a', color: '#fff' }
}

const FormBadge: React.FC<{ r: string }> = ({ r }) => {
  const theme = useTheme()
  const colors = formColor(r, theme)
  return (
    <Box sx={{
      ...colors,
      width: 18, height: 18, borderRadius: 0.5,
      display: 'inline-flex', alignItems: 'center', justifyContent: 'center',
      fontSize: '0.65rem', fontWeight: 700,
    }}>
      {r}
    </Box>
  )
}

const MatchRow: React.FC<Props> = ({ match, selected, onClick }) => {
  const theme = useTheme()
  const dt = new Date(match.matchDate)
  const timeStr = dt.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
  const dateStr = dt.toLocaleDateString([], { weekday: 'short', month: 'short', day: 'numeric' })

  return (
    <Box
      onClick={onClick}
      sx={{
        p: 1.5,
        borderRadius: 1.5,
        cursor: 'pointer',
        bgcolor: selected ? 'rgba(0,230,118,0.07)' : 'transparent',
        border: selected ? `1px solid rgba(0,230,118,0.25)` : '1px solid transparent',
        '&:hover': { bgcolor: selected ? 'rgba(0,230,118,0.07)' : 'rgba(255,255,255,0.03)' },
        transition: 'all 0.15s',
        mb: 0.5,
      }}
    >
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 0.5 }}>
        <Typography variant="caption" color="text.secondary" sx={{ fontSize: '0.7rem' }}>
          {match.competition}
        </Typography>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5, color: 'text.secondary' }}>
          <AccessTime sx={{ fontSize: 11 }} />
          <Typography variant="caption" sx={{ fontSize: '0.7rem' }}>{timeStr}</Typography>
        </Box>
      </Box>

      <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
        <Typography variant="body2" fontWeight={600} noWrap sx={{ maxWidth: '42%' }}>
          {match.homeTeamName}
        </Typography>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
          {match.homeScore != null ? (
            <Typography variant="body2" fontWeight={700} color="primary">
              {match.homeScore} – {match.awayScore}
            </Typography>
          ) : (
            <Typography variant="caption" color="text.secondary" sx={{ px: 1, py: 0.25, bgcolor: 'rgba(255,255,255,0.06)', borderRadius: 1 }}>
              vs
            </Typography>
          )}
        </Box>
        <Typography variant="body2" fontWeight={600} noWrap sx={{ maxWidth: '42%', textAlign: 'right' }}>
          {match.awayTeamName}
        </Typography>
      </Box>

      <Typography variant="caption" color="text.secondary" sx={{ fontSize: '0.7rem' }}>{dateStr}</Typography>
    </Box>
  )
}

export default MatchRow
export { FormBadge }
