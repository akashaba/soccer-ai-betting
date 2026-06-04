package com.socceraibet.dto;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class PredictionDto {
    private Long matchId;
    private Double homeWinProbability;
    private Double drawProbability;
    private Double awayWinProbability;
    private Double confidence;
    private String modelVersion;
}
