package com.socceraibet.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data @Builder
public class MatchDto {
    private Long id;
    private String homeTeamName;
    private String awayTeamName;
    private String competition;
    private String season;
    private LocalDateTime matchDate;
    private String status;
    private Integer homeScore;
    private Integer awayScore;
    private String result;
    private PredictionDto prediction;
    private List<MarketPredictionDto> markets;
}
