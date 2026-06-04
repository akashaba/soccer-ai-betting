import React from 'react'
import { Box, Typography } from '@mui/material'
import { useLocation } from 'react-router-dom'

const Placeholder: React.FC = () => {
  const { pathname } = useLocation()
  const label = pathname.replace('/', '').replace(/-/g, ' ')
    .split(' ').map(w => w.charAt(0).toUpperCase() + w.slice(1)).join(' ')

  return (
    <Box>
      <Typography variant="h5" fontWeight={700} sx={{ mb: 1 }}>{label || 'Page'}</Typography>
      <Typography variant="body2" color="text.secondary">
        This section is coming soon.
      </Typography>
    </Box>
  )
}

export default Placeholder
