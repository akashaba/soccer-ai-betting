import React from 'react'
import { Box, Paper, Typography, Chip, useTheme } from '@mui/material'
import { TrendingUp, TrendingDown } from '@mui/icons-material'

interface Props {
  title: string
  value: string
  change: number
  changeLabel?: string
  icon?: React.ReactNode
  color?: string
}

const StatCard: React.FC<Props> = ({ title, value, change, changeLabel, icon, color }) => {
  const theme = useTheme()
  const positive = change >= 0

  return (
    <Paper sx={{ p: 2.5, borderRadius: 2, height: '100%' }}>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 1.5 }}>
        <Typography variant="body2" color="text.secondary" sx={{ fontSize: '0.8rem', fontWeight: 500 }}>
          {title}
        </Typography>
        {icon && (
          <Box sx={{
            p: 1, borderRadius: 1.5,
            bgcolor: color ? `${color}22` : 'rgba(0,230,118,0.12)',
            color: color || theme.palette.primary.main,
          }}>
            {icon}
          </Box>
        )}
      </Box>
      <Typography variant="h5" fontWeight={700} sx={{ mb: 1, color: color || 'text.primary' }}>
        {value}
      </Typography>
      <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
        {positive ? (
          <TrendingUp sx={{ fontSize: 14, color: theme.palette.success.main }} />
        ) : (
          <TrendingDown sx={{ fontSize: 14, color: theme.palette.error.main }} />
        )}
        <Typography
          variant="caption"
          sx={{ color: positive ? theme.palette.success.main : theme.palette.error.main, fontWeight: 600 }}
        >
          {positive ? '+' : ''}{change.toFixed(1)}%
        </Typography>
        <Typography variant="caption" color="text.secondary">
          {changeLabel || 'vs last 30 days'}
        </Typography>
      </Box>
    </Paper>
  )
}

export default StatCard
