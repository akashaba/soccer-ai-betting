import React from 'react'
import { Box, Typography } from '@mui/material'

const HeadToHead: React.FC = () => (
  <Box>
    <Typography variant="h5" fontWeight={700} sx={{ mb: 1 }}>Head to Head</Typography>
    <Typography variant="body2" color="text.secondary">
      H2H feature analysis — select two teams to compare historical head-to-head statistics.
    </Typography>
  </Box>
)

export default HeadToHead
