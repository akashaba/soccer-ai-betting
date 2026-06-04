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

    private String marketType;
    private String selection;
    private BigDecimal modelProbability;
    private BigDecimal bookmakerOdds;
    private BigDecimal impliedProbability;
    private BigDecimal valueEdge;
    private String confidence;
    private LocalDateTime createdAt;
}
