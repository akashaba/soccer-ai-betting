package com.socceraibet.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "team_match_features")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamMatchFeature {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long matchId;
    private Long teamId;
    private Boolean isHome;
    private Integer matchesPlayedLast10;
    private Integer winsLast10;
    private Integer drawsLast10;
    private Integer lossesLast10;
    private Integer goalsScoredLast10;
    private Integer goalsConcededLast10;
    private BigDecimal avgGoalsScored;
    private BigDecimal avgGoalsConceded;
    private Integer cleanSheets;
    private Integer failedToScore;
    private BigDecimal over15Rate;
    private BigDecimal over25Rate;
    private BigDecimal over35Rate;
    private BigDecimal over45Rate;
    private BigDecimal bttsRate;
    private BigDecimal scoredFirstRate;
    private BigDecimal concededFirstRate;
    private BigDecimal firstHalfGoalRate;
    private BigDecimal secondHalfGoalRate;
    private BigDecimal winBy2PlusRate;
    private BigDecimal loseBy2PlusRate;
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() { createdAt = LocalDateTime.now(); }
}
