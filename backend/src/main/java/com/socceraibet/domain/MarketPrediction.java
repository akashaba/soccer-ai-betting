package com.socceraibet.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "market_predictions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarketPrediction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id")
    private Match match;

    @Column(name = "market_type")
    private String marketType;
    private String selection;
    @Column(name = "model_probability")
    private BigDecimal modelProbability;
    @Column(name = "bookmaker_odds")
    private BigDecimal bookmakerOdds;
    @Column(name = "implied_probability")
    private BigDecimal impliedProbability;
    @Column(name = "value_edge")
    private BigDecimal valueEdge;
    private String confidence;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
