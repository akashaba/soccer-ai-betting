package com.socceraibet.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "odds")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Odds {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id")
    private Match match;

    private String bookmaker;
    @Column(name = "home_odds")
    private BigDecimal homeOdds;
    @Column(name = "draw_odds")
    private BigDecimal drawOdds;
    @Column(name = "away_odds")
    private BigDecimal awayOdds;
    @Column(name = "over_2_5_odds")
    private BigDecimal over25Odds;
    @Column(name = "under_2_5_odds")
    private BigDecimal under25Odds;
    @Column(name = "btts_yes_odds")
    private BigDecimal bttsYesOdds;
    @Column(name = "btts_no_odds")
    private BigDecimal bttsNoOdds;
    @Column(name = "is_closing")
    private Boolean isClosing;
    @Column(name = "recorded_at")
    private LocalDateTime recordedAt;
}
