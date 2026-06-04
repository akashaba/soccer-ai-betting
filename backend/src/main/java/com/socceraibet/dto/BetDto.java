package com.socceraibet.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder
public class BetDto {
    private Long id;
    private Long matchId;
    private String homeTeam;
    private String awayTeam;
    private String market;
    private String selection;
    private BigDecimal stake;
    private BigDecimal odds;
    private String result;
    private BigDecimal profit;
    private LocalDateTime placedAt;
    private LocalDateTime settledAt;
}
