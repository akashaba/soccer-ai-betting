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
    @Column(name = "match_id")
    private Long matchId;
    @Column(name = "team_id")
    private Long teamId;
    @Column(name = "is_home")
    private Boolean isHome;
    @Column(name = "matches_played_last10")
    private Integer matchesPlayedLast10;
    @Column(name = "wins_last10")
    private Integer winsLast10;
    @Column(name = "draws_last10")
    private Integer drawsLast10;
    @Column(name = "losses_last10")
    private Integer lossesLast10;
    @Column(name = "goals_scored_last10")
    private Integer goalsScoredLast10;
    @Column(name = "goals_conceded_last10")
    private Integer goalsConcededLast10;
    @Column(name = "avg_goals_scored")
    private BigDecimal avgGoalsScored;
    @Column(name = "avg_goals_conceded")
    private BigDecimal avgGoalsConceded;
    @Column(name = "clean_sheets")
    private Integer cleanSheets;
    @Column(name = "failed_to_score")
    private Integer failedToScore;
    @Column(name = "over_1_5_rate")
    private BigDecimal over15Rate;
    @Column(name = "over_2_5_rate")
    private BigDecimal over25Rate;
    @Column(name = "over_3_5_rate")
    private BigDecimal over35Rate;
    @Column(name = "over_4_5_rate")
    private BigDecimal over45Rate;
    @Column(name = "btts_rate")
    private BigDecimal bttsRate;
    @Column(name = "scored_first_rate")
    private BigDecimal scoredFirstRate;
    @Column(name = "conceded_first_rate")
    private BigDecimal concededFirstRate;
    @Column(name = "first_half_goal_rate")
    private BigDecimal firstHalfGoalRate;
    @Column(name = "second_half_goal_rate")
    private BigDecimal secondHalfGoalRate;
    @Column(name = "win_by_2_plus_rate")
    private BigDecimal winBy2PlusRate;
    @Column(name = "lose_by_2_plus_rate")
    private BigDecimal loseBy2PlusRate;
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() { createdAt = LocalDateTime.now(); }
}
