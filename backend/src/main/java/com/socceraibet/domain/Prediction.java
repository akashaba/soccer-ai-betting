package com.socceraibet.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "predictions")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Prediction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "match_id", unique = true)
    private Match match;

    @Column(name = "home_win_probability", precision = 6, scale = 4)
    private BigDecimal homeWinProbability;
    @Column(name = "draw_probability", precision = 6, scale = 4)
    private BigDecimal drawProbability;
    @Column(name = "away_win_probability", precision = 6, scale = 4)
    private BigDecimal awayWinProbability;
    @Column(name = "confidence", precision = 6, scale = 4)
    private BigDecimal confidence;
    @Column(name = "model_version")
    private String modelVersion;
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() { createdAt = LocalDateTime.now(); }
}
