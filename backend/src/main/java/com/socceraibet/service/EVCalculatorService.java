package com.socceraibet.service;

import com.socceraibet.domain.MarketPrediction;
import com.socceraibet.dto.MarketPredictionDto;
import com.socceraibet.repository.MarketPredictionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EVCalculatorService {

    private final MarketPredictionRepository marketPredictionRepo;

    @Value("${app.betting.min-edge:0.05}")
    private double minEdge;

    @Value("${app.betting.min-confidence:0.55}")
    private double minConfidence;

    /**
     * Value Edge = (Model Probability - Implied Probability) / Implied Probability
     * Returns true if the bet has positive expected value above threshold.
     */
    public boolean isValueBet(BigDecimal modelProb, BigDecimal bookmakerOdds) {
        if (modelProb == null || bookmakerOdds == null) return false;
        BigDecimal impliedProb = BigDecimal.ONE.divide(bookmakerOdds, 6, RoundingMode.HALF_UP);
        BigDecimal edge = modelProb.subtract(impliedProb);
        return edge.doubleValue() >= minEdge && modelProb.doubleValue() >= minConfidence;
    }

    public BigDecimal calculateValueEdge(BigDecimal modelProb, BigDecimal bookmakerOdds) {
        if (modelProb == null || bookmakerOdds == null) return BigDecimal.ZERO;
        BigDecimal impliedProb = BigDecimal.ONE.divide(bookmakerOdds, 6, RoundingMode.HALF_UP);
        return modelProb.subtract(impliedProb).setScale(4, RoundingMode.HALF_UP);
    }

    public List<MarketPredictionDto> getTopValueBets(double minEdgeOverride) {
        double edge = minEdgeOverride > 0 ? minEdgeOverride : minEdge;
        return marketPredictionRepo.findValueBets(BigDecimal.valueOf(edge)).stream()
                .map(this::toDto)
                .toList();
    }

    private MarketPredictionDto toDto(MarketPrediction mp) {
        return MarketPredictionDto.builder()
                .id(mp.getId())
                .matchId(mp.getMatch().getId())
                .homeTeam(mp.getMatch().getHomeTeam().getName())
                .awayTeam(mp.getMatch().getAwayTeam().getName())
                .competition(mp.getMatch().getCompetition().getName())
                .marketType(mp.getMarketType())
                .selection(mp.getSelection())
                .modelProbability(mp.getModelProbability())
                .bookmakerOdds(mp.getBookmakerOdds())
                .impliedProbability(mp.getImpliedProbability())
                .valueEdge(mp.getValueEdge())
                .confidence(mp.getConfidence())
                .build();
    }
}
