package com.socceraibet.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data @Builder
public class DashboardDto {
    private BigDecimal bankroll;
    private BigDecimal totalRoi;
    private Double winRate;
    private BigDecimal totalProfit;
    private Double bankrollChange30d;
    private Double roiChange30d;
    private Double winRateChange30d;
    private Double profitChange30d;
    private List<MatchDto> upcomingMatches;
    private List<MarketPredictionDto> topValueBets;
    private List<BetDto> recentBets;
}
