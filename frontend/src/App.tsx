import React from 'react'
import { BrowserRouter, Routes, Route } from 'react-router-dom'
import Layout from './components/Layout'
import Dashboard from './pages/Dashboard'
import Matches from './pages/Matches'
import Predictions from './pages/Predictions'
import ValueBets from './pages/ValueBets'
import BetHistory from './pages/BetHistory'
import BankrollManager from './pages/BankrollManager'
import HeadToHead from './pages/HeadToHead'
import Placeholder from './pages/Placeholder'

const App: React.FC = () => (
  <BrowserRouter>
    <Layout>
      <Routes>
        <Route path="/" element={<Dashboard />} />
        <Route path="/matches" element={<Matches />} />
        <Route path="/predictions" element={<Predictions />} />
        <Route path="/value-bets" element={<ValueBets />} />
        <Route path="/my-bets" element={<BetHistory />} />
        <Route path="/bet-slip" element={<BetHistory />} />
        <Route path="/bankroll" element={<BankrollManager />} />
        <Route path="/performance" element={<BankrollManager />} />
        <Route path="/head-to-head" element={<HeadToHead />} />
        <Route path="*" element={<Placeholder />} />
      </Routes>
    </Layout>
  </BrowserRouter>
)

export default App
