import React, { useEffect, useState } from 'react'
import { Box, Paper, Typography, CircularProgress, Grid } from '@mui/material'
import { AccountBalance, TrendingUp, EmojiEvents, Paid } from '@mui/icons-material'
import { fetchDashboard, DashboardData } from '../api'
import StatCard from '../components/StatCard'

const BankrollManager: React.FC = () => {
  const [data, setData] = useState<DashboardData | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    fetchDashboard().then(setData).finally(() => setLoading(false))
  }, [])

  if (loading) return <Box sx={{ display: 'flex', justifyContent: 'center', pt: 8 }}><CircularProgress /></Box>

  return (
    <Box>
      <Typography variant="h5" fontWeight={700} sx={{ mb: 1 }}>Bankroll Manager</Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>Track your bankroll growth and betting performance</Typography>

      {data && (
        <Grid container spacing={2}>
          <Grid item xs={12} sm={6} md={3}>
            <StatCard title="Current Bankroll" value={`$${Number(data.bankroll).toFixed(2)}`} change={data.bankrollChange30d ?? 0} icon={<AccountBalance sx={{ fontSize: 18 }} />} />
          </Grid>
          <Grid item xs={12} sm={6} md={3}>
            <StatCard title="Total ROI" value={`${Number(data.totalRoi).toFixed(2)}%`} change={data.roiChange30d ?? 0} icon={<TrendingUp sx={{ fontSize: 18 }} />} />
          </Grid>
          <Grid item xs={12} sm={6} md={3}>
            <StatCard title="Win Rate" value={`${Number(data.winRate).toFixed(1)}%`} change={data.winRateChange30d ?? 0} icon={<EmojiEvents sx={{ fontSize: 18 }} />} />
          </Grid>
          <Grid item xs={12} sm={6} md={3}>
            <StatCard title="Net Profit" value={`$${Number(data.totalProfit).toFixed(2)}`} change={data.profitChange30d ?? 0} icon={<Paid sx={{ fontSize: 18 }} />} />
          </Grid>
        </Grid>
      )}
    </Box>
  )
}

export default BankrollManager
