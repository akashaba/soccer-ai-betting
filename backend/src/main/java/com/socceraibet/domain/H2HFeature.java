package com.socceraibet.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "head_to_head_features")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class H2HFeature {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "match_id")
    private Long matchId;
    @Column(name = "home_team_id")
    private Long homeTeamId;
    @Column(name = "away_team_id")
    private Long awayTeamId;
    @Column(name = "h2h_matches_count")
    private Integer h2hMatchesCount;
    @Column(name = "home_team_h2h_wins")
    private Integer homeTeamH2hWins;
    @Column(name = "away_team_h2h_wins")
    private Integer awayTeamH2hWins;
    @Column(name = "h2h_draws")
    private Integer h2hDraws;
    @Column(name = "h2h_total_goals")
    private Integer h2hTotalGoals;
    @Column(name = "h2h_avg_goals")
    private BigDecimal h2hAvgGoals;
    @Column(name = "h2h_over_1_5_rate")
    private BigDecimal h2hOver15Rate;
    @Column(name = "h2h_over_2_5_rate")
    private BigDecimal h2hOver25Rate;
    @Column(name = "h2h_over_3_5_rate")
    private BigDecimal h2hOver35Rate;
    @Column(name = "h2h_btts_rate")
    private BigDecimal h2hBttsRate;
    @Column(name = "h2h_home_scored_first_rate")
    private BigDecimal h2hHomeScoredFirstRate;
    @Column(name = "h2h_away_scored_first_rate")
    private BigDecimal h2hAwayScoredFirstRate;
    @Column(name = "h2h_home_win_by_2_plus_rate")
    private BigDecimal h2hHomeWinBy2PlusRate;
    @Column(name = "h2h_away_win_by_2_plus_rate")
    private BigDecimal h2hAwayWinBy2PlusRate;
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() { createdAt = LocalDateTime.now(); }
}
