package com.socceraibet.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "matches")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Match {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competition_id")
    private Competition competition;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "home_team_id")
    private Team homeTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "away_team_id")
    private Team awayTeam;

    private LocalDateTime matchDate;
    private String season;
    private String status;

    // Full-time
    private Integer homeScore;
    private Integer awayScore;

    // Half-time
    private Integer hthg;
    private Integer htag;
    private String htr;

    // Shots
    private Integer hs;
    @Column(name = "as_shots")
    private Integer asShots;
    private Integer hst;
    private Integer ast;

    // Fouls / corners / cards
    private Integer hf;
    private Integer af;
    private Integer hc;
    private Integer ac;
    private Integer hy;
    private Integer ay;
    private Integer hr;
    private Integer ar;

    private String result;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
