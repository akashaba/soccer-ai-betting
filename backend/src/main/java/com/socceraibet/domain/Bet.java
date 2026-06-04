package com.socceraibet.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bet {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id")
    private Match match;

    private String market;
    private String selection;
    private BigDecimal stake;
    private BigDecimal odds;
    private String result;
    private BigDecimal profit;
    private LocalDateTime placedAt;
    private LocalDateTime settledAt;
}
