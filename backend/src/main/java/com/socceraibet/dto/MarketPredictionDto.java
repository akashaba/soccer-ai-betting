package com.socceraibet.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data @Builder
public class MarketPredictionDto {
    private Long id;
    private Long matchId;
    private String homeTeam;
    private String awayTeam;
    private String competition;
    private String marketType;
    private String selection;
    private BigDecimal modelProbability;
    private BigDecimal bookmakerOdds;
    private BigDecimal impliedProbability;
    private BigDecimal valueEdge;
    private String confidence;
}
