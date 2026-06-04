import { createTheme } from '@mui/material/styles'

const theme = createTheme({
  palette: {
    mode: 'dark',
    primary: {
      main: '#00e676',
      dark: '#00b248',
      light: '#33eb91',
      contrastText: '#0a0f1e',
    },
    secondary: {
      main: '#1565c0',
    },
    background: {
      default: '#0a0f1e',
      paper: '#0d1628',
    },
    text: {
      primary: '#e8eaf6',
      secondary: '#90a4ae',
    },
    success: { main: '#00e676' },
    error: { main: '#f44336' },
    warning: { main: '#ff9800' },
    divider: 'rgba(255,255,255,0.08)',
  },
  typography: {
    fontFamily: 'Inter, system-ui, sans-serif',
    h4: { fontWeight: 700 },
    h5: { fontWeight: 600 },
    h6: { fontWeight: 600 },
    subtitle1: { fontWeight: 500 },
  },
  components: {
    MuiPaper: {
      styleOverrides: {
        root: {
          backgroundImage: 'none',
          backgroundColor: '#0d1628',
          border: '1px solid rgba(255,255,255,0.06)',
        },
      },
    },
    MuiButton: {
      styleOverrides: {
        contained: {
          fontWeight: 600,
          textTransform: 'none',
          borderRadius: 8,
        },
        outlined: { textTransform: 'none', borderRadius: 8 },
      },
    },
    MuiChip: {
      styleOverrides: {
        root: { fontWeight: 600, fontSize: '0.7rem' },
      },
    },
    MuiDrawer: {
      styleOverrides: {
        paper: {
          backgroundColor: '#0b1120',
          border: 'none',
          borderRight: '1px solid rgba(255,255,255,0.06)',
        },
      },
    },
  },
})

export default theme
