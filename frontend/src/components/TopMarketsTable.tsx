import React from 'react'
import {
  Box, Typography, Button, Chip, Table, TableBody,
  TableCell, TableContainer, TableHead, TableRow, useTheme,
} from '@mui/material'
import { ValueBet } from '../api'

interface Props {
  markets: ValueBet[]
  onBet?: (vb: ValueBet) => void
}

const TopMarketsTable: React.FC<Props> = ({ markets, onBet }) => {
  const theme = useTheme()

  const edgeColor = (edge: number) => {
    if (edge >= 0.12) return theme.palette.success.main
    if (edge >= 0.06) return theme.palette.warning.main
    return theme.palette.text.secondary
  }

  return (
    <Box>
      <Typography variant="subtitle2" fontWeight={600} sx={{ mb: 1 }}>
        Top Markets
      </Typography>
      <TableContainer>
        <Table size="small">
          <TableHead>
            <TableRow>
              {['Market', 'Prediction', 'Book Odds', 'Value Edge', ''].map(h => (
                <TableCell key={h} sx={{ color: 'text.secondary', fontSize: '0.72rem', borderColor: 'divider', fontWeight: 600, py: 0.75 }}>
                  {h}
                </TableCell>
              ))}
            </TableRow>
          </TableHead>
          <TableBody>
            {markets.length === 0 && (
              <TableRow>
                <TableCell colSpan={5} sx={{ textAlign: 'center', color: 'text.secondary', borderColor: 'divider' }}>
                  No markets available
                </TableCell>
              </TableRow>
            )}
            {markets.map(vb => (
              <TableRow key={vb.id} sx={{ '&:last-child td': { border: 0 } }}>
                <TableCell sx={{ borderColor: 'divider', py: 0.75 }}>
                  <Typography variant="caption" fontWeight={600}>{vb.marketType}</Typography>
                </TableCell>
                <TableCell sx={{ borderColor: 'divider', py: 0.75 }}>
                  <Chip label={vb.selection} size="small" variant="outlined" sx={{ fontSize: '0.68rem' }} />
                </TableCell>
                <TableCell sx={{ borderColor: 'divider', py: 0.75 }}>
                  <Typography variant="caption" fontWeight={700}>{Number(vb.bookmakerOdds).toFixed(2)}</Typography>
                </TableCell>
                <TableCell sx={{ borderColor: 'divider', py: 0.75 }}>
                  <Typography variant="caption" fontWeight={700} sx={{ color: edgeColor(Number(vb.valueEdge)) }}>
                    +{(Number(vb.valueEdge) * 100).toFixed(1)}%
                  </Typography>
                </TableCell>
                <TableCell sx={{ borderColor: 'divider', py: 0.75 }}>
                  <Button
                    size="small"
                    variant="contained"
                    onClick={() => onBet?.(vb)}
                    sx={{ py: 0.25, px: 1.25, minWidth: 0, fontSize: '0.72rem' }}
                  >
                    Bet
                  </Button>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>
    </Box>
  )
}

export default TopMarketsTable
