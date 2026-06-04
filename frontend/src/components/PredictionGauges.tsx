import React from 'react'
import { Box, Typography, LinearProgress, useTheme } from '@mui/material'

interface Props {
  homeWin: number
  draw: number
  awayWin: number
  homeTeam: string
  awayTeam: string
}

const ProbBar: React.FC<{ label: string; pct: number; color: string }> = ({ label, pct, color }) => (
  <Box sx={{ mb: 1.5 }}>
    <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 0.5 }}>
      <Typography variant="caption" color="text.secondary">{label}</Typography>
      <Typography variant="caption" fontWeight={700} sx={{ color }}>{(pct * 100).toFixed(1)}%</Typography>
    </Box>
    <LinearProgress
      variant="determinate"
      value={pct * 100}
      sx={{
        height: 8, borderRadius: 4,
        bgcolor: 'rgba(255,255,255,0.08)',
        '& .MuiLinearProgress-bar': { bgcolor: color, borderRadius: 4 },
      }}
    />
  </Box>
)

const PredictionGauges: React.FC<Props> = ({ homeWin, draw, awayWin, homeTeam, awayTeam }) => {
  const theme = useTheme()
  return (
    <Box>
      <Typography variant="subtitle2" fontWeight={600} sx={{ mb: 1.5 }}>
        AI Predictions
      </Typography>
      <ProbBar label={`${homeTeam} Win`} pct={homeWin} color={theme.palette.primary.main} />
      <ProbBar label="Draw" pct={draw} color={theme.palette.warning.main} />
      <ProbBar label={`${awayTeam} Win`} pct={awayWin} color={theme.palette.error.main} />
    </Box>
  )
}

export default PredictionGauges
