package com.socceraibet.repository;

import com.socceraibet.domain.Odds;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OddsRepository extends JpaRepository<Odds, Long> {
    Optional<Odds> findByMatchIdAndBookmakerAndIsClosing(Long matchId, String bookmaker, Boolean isClosing);
    java.util.List<Odds> findByMatchId(Long matchId);
}
