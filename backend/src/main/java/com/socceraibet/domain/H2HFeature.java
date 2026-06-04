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
    private Long matchId;
    private Long homeTeamId;
    private Long awayTeamId;
    private Integer h2hMatchesCount;
    private Integer homeTeamH2hWins;
    private Integer awayTeamH2hWins;
    private Integer h2hDraws;
    private Integer h2hTotalGoals;
    private BigDecimal h2hAvgGoals;
    private BigDecimal h2hOver15Rate;
    private BigDecimal h2hOver25Rate;
    private BigDecimal h2hOver35Rate;
    private BigDecimal h2hBttsRate;
    private BigDecimal h2hHomeScoredFirstRate;
    private BigDecimal h2hAwayScoredFirstRate;
    private BigDecimal h2hHomeWinBy2PlusRate;
    private BigDecimal h2hAwayWinBy2PlusRate;
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() { createdAt = LocalDateTime.now(); }
}
