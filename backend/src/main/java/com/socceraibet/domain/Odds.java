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
    private BigDecimal homeOdds;
    private BigDecimal drawOdds;
    private BigDecimal awayOdds;
    private BigDecimal over25Odds;
    private BigDecimal under25Odds;
    private BigDecimal bttsYesOdds;
    private BigDecimal bttsNoOdds;
    private Boolean isClosing;
    private LocalDateTime recordedAt;
}
