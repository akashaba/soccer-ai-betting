package com.socceraibet.service;

import com.socceraibet.domain.Bet;
import com.socceraibet.dto.BetDto;
import com.socceraibet.dto.PlaceBetRequest;
import com.socceraibet.repository.BetRepository;
import com.socceraibet.repository.MatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BankrollService {

    private final BetRepository betRepo;
    private final MatchRepository matchRepo;

    @Value("${app.betting.max-stake-pct:0.02}")
    private double maxStakePct;

    @Value("${app.betting.starting-bankroll:1000.00}")
    private double startingBankroll;

    public BigDecimal getCurrentBankroll() {
        BigDecimal profit = betRepo.calculateTotalProfit();
        BigDecimal starting = BigDecimal.valueOf(startingBankroll);
        return starting.add(profit == null ? BigDecimal.ZERO : profit);
    }

    public BigDecimal getMaxStake() {
        return getCurrentBankroll().multiply(BigDecimal.valueOf(maxStakePct)).setScale(2, RoundingMode.FLOOR);
    }

    public BigDecimal getTotalRoi() {
        BigDecimal profit = betRepo.calculateTotalProfit();
        if (profit == null || profit.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        long totalBets = betRepo.countSettled();
        if (totalBets == 0) return BigDecimal.ZERO;
        BigDecimal totalStaked = betRepo.sumTotalStake();
        if (totalStaked == null || totalStaked.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        return profit.divide(totalStaked, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
    }

    public double getWinRate() {
        long wins = betRepo.countWins();
        long settled = betRepo.countSettled();
        if (settled == 0) return 0.0;
        return (double) wins / settled * 100;
    }

    @Transactional
    public BetDto placeBet(PlaceBetRequest req) {
        BigDecimal maxStake = getMaxStake();
        BigDecimal stake = req.getStake().min(maxStake);

        Bet bet = Bet.builder()
                .match(matchRepo.findById(req.getMatchId()).orElseThrow())
                .market(req.getMarket())
                .selection(req.getSelection())
                .stake(stake)
                .odds(req.getOdds())
                .result("PENDING")
                .build();
        bet = betRepo.save(bet);
        return toBetDto(bet);
    }

    public List<BetDto> getAllBets() {
        return betRepo.findAllByOrderByPlacedAtDesc().stream().map(this::toBetDto).toList();
    }

    private BetDto toBetDto(Bet b) {
        return BetDto.builder()
                .id(b.getId())
                .matchId(b.getMatch().getId())
                .homeTeam(b.getMatch().getHomeTeam().getName())
                .awayTeam(b.getMatch().getAwayTeam().getName())
                .market(b.getMarket())
                .selection(b.getSelection())
                .stake(b.getStake())
                .odds(b.getOdds())
                .result(b.getResult())
                .profit(b.getProfit())
                .placedAt(b.getPlacedAt())
                .settledAt(b.getSettledAt())
                .build();
    }
}
