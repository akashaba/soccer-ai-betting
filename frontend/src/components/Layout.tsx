import React, { useState } from 'react'
import {
  Box, Drawer, List, ListItem, ListItemIcon, ListItemText,
  ListSubheader, Typography, Avatar, Badge, IconButton,
  Tooltip, Divider, useTheme,
} from '@mui/material'
import {
  Dashboard as DashboardIcon,
  SportsSoccer as MatchesIcon,
  Psychology as PredictionsIcon,
  TrendingUp as ValueBetsIcon,
  Analytics as AnalyticsIcon,
  CompareArrows as H2HIcon,
  ShowChart as FormIcon,
  Person as PlayerIcon,
  Receipt as BetSlipIcon,
  ListAlt as MyBetsIcon,
  AccountBalance as BankrollIcon,
  BarChart as PerformanceIcon,
  Public as LeaguesIcon,
  Notifications as AlertsIcon,
  Settings as SettingsIcon,
  Brightness4 as DarkIcon,
  NotificationsActive as BellIcon,
} from '@mui/icons-material'
import { useNavigate, useLocation } from 'react-router-dom'

const DRAWER_WIDTH = 240

interface NavItem {
  label: string
  icon: React.ReactNode
  path: string
}

const ANALYTICS_ITEMS: NavItem[] = [
  { label: 'Overview', icon: <DashboardIcon />, path: '/' },
  { label: 'Matches', icon: <MatchesIcon />, path: '/matches' },
  { label: 'Predictions', icon: <PredictionsIcon />, path: '/predictions' },
  { label: 'Value Bets', icon: <ValueBetsIcon />, path: '/value-bets' },
  { label: 'Market Analyzer', icon: <AnalyticsIcon />, path: '/market-analyzer' },
  { label: 'Head to Head', icon: <H2HIcon />, path: '/head-to-head' },
  { label: 'Team Form', icon: <FormIcon />, path: '/team-form' },
  { label: 'Player Props', icon: <PlayerIcon />, path: '/player-props' },
]

const BETTING_ITEMS: NavItem[] = [
  { label: 'Bet Slip', icon: <BetSlipIcon />, path: '/bet-slip' },
  { label: 'My Bets', icon: <MyBetsIcon />, path: '/my-bets' },
  { label: 'Bankroll', icon: <BankrollIcon />, path: '/bankroll' },
  { label: 'Performance', icon: <PerformanceIcon />, path: '/performance' },
]

const SETTINGS_ITEMS: NavItem[] = [
  { label: 'Leagues', icon: <LeaguesIcon />, path: '/leagues' },
  { label: 'Alerts', icon: <AlertsIcon />, path: '/alerts' },
  { label: 'Settings', icon: <SettingsIcon />, path: '/settings' },
]

interface Props {
  children: React.ReactNode
}

const Layout: React.FC<Props> = ({ children }) => {
  const theme = useTheme()
  const navigate = useNavigate()
  const location = useLocation()

  const navItem = (item: NavItem) => {
    const active = location.pathname === item.path
    return (
      <ListItem
        key={item.path}
        button
        onClick={() => navigate(item.path)}
        sx={{
          borderRadius: 1,
          mx: 1,
          mb: 0.25,
          color: active ? theme.palette.primary.main : theme.palette.text.secondary,
          bgcolor: active ? 'rgba(0,230,118,0.08)' : 'transparent',
          '&:hover': {
            bgcolor: active ? 'rgba(0,230,118,0.12)' : 'rgba(255,255,255,0.04)',
            color: active ? theme.palette.primary.main : theme.palette.text.primary,
          },
          transition: 'all 0.15s',
        }}
      >
        <ListItemIcon sx={{ minWidth: 36, color: 'inherit' }}>{item.icon}</ListItemIcon>
        <ListItemText
          primary={item.label}
          primaryTypographyProps={{ fontSize: '0.85rem', fontWeight: active ? 600 : 400 }}
        />
      </ListItem>
    )
  }

  const sectionHeader = (label: string) => (
    <ListSubheader
      sx={{
        bgcolor: 'transparent',
        color: theme.palette.text.secondary,
        fontSize: '0.68rem',
        fontWeight: 700,
        letterSpacing: '0.12em',
        textTransform: 'uppercase',
        px: 2,
        pt: 2,
        pb: 0.5,
        lineHeight: 1.4,
      }}
    >
      {label}
    </ListSubheader>
  )

  const drawer = (
    <Box sx={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
      {/* Logo */}
      <Box sx={{ px: 2.5, py: 2.5, display: 'flex', alignItems: 'center', gap: 1.5 }}>
        <Box
          sx={{
            width: 36, height: 36, borderRadius: 1.5,
            bgcolor: theme.palette.primary.main,
            display: 'flex', alignItems: 'center', justifyContent: 'center',
          }}
        >
          <MatchesIcon sx={{ color: '#0a0f1e', fontSize: 20 }} />
        </Box>
        <Box>
          <Typography variant="caption" fontWeight={700} color="primary" sx={{ display: 'block', lineHeight: 1.2, fontSize: '0.65rem', letterSpacing: '0.06em' }}>
            SOCCER AI BETTING
          </Typography>
          <Typography variant="caption" color="text.secondary" sx={{ fontSize: '0.6rem' }}>
            ANALYTICS
          </Typography>
        </Box>
      </Box>
      <Divider />

      <Box sx={{ flex: 1, overflowY: 'auto', mt: 1 }}>
        <List dense disablePadding>
          {sectionHeader('Analytics')}
          {ANALYTICS_ITEMS.map(navItem)}
          {sectionHeader('Betting')}
          {BETTING_ITEMS.map(navItem)}
          {sectionHeader('Settings')}
          {SETTINGS_ITEMS.map(navItem)}
        </List>
      </Box>

      {/* User profile */}
      <Divider />
      <Box sx={{ px: 2, py: 1.5, display: 'flex', alignItems: 'center', gap: 1.5 }}>
        <Avatar sx={{ width: 34, height: 34, bgcolor: theme.palette.primary.main, color: '#0a0f1e', fontSize: '0.85rem', fontWeight: 700 }}>
          JD
        </Avatar>
        <Box sx={{ flex: 1, minWidth: 0 }}>
          <Typography variant="body2" fontWeight={600} noWrap>John Doe</Typography>
          <Typography variant="caption" color="primary" sx={{ fontSize: '0.7rem' }}>Pro Plan</Typography>
        </Box>
      </Box>
    </Box>
  )

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh', bgcolor: 'background.default' }}>
      <Drawer
        variant="permanent"
        sx={{ width: DRAWER_WIDTH, flexShrink: 0, '& .MuiDrawer-paper': { width: DRAWER_WIDTH, boxSizing: 'border-box' } }}
      >
        {drawer}
      </Drawer>

      <Box component="main" sx={{ flex: 1, display: 'flex', flexDirection: 'column', minWidth: 0 }}>
        {/* Top bar */}
        <Box sx={{
          height: 56, display: 'flex', alignItems: 'center',
          px: 3, gap: 2,
          borderBottom: '1px solid rgba(255,255,255,0.06)',
          bgcolor: '#0d1628',
          position: 'sticky', top: 0, zIndex: 100,
        }}>
          <Box sx={{ flex: 1 }} />
          <Tooltip title="Toggle dark mode">
            <IconButton size="small" sx={{ color: 'text.secondary' }}>
              <DarkIcon fontSize="small" />
            </IconButton>
          </Tooltip>
          <Tooltip title="Notifications">
            <IconButton size="small" sx={{ color: 'text.secondary' }}>
              <Badge badgeContent={5} color="primary">
                <BellIcon fontSize="small" />
              </Badge>
            </IconButton>
          </Tooltip>
          <Avatar sx={{ width: 30, height: 30, bgcolor: theme.palette.primary.main, color: '#0a0f1e', fontSize: '0.75rem', fontWeight: 700 }}>
            JD
          </Avatar>
        </Box>

        <Box sx={{ flex: 1, p: 3, overflowY: 'auto' }}>
          {children}
        </Box>
      </Box>
    </Box>
  )
}

export default Layout
