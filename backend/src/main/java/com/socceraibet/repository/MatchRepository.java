package com.socceraibet.repository;

import com.socceraibet.domain.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MatchRepository extends JpaRepository<Match, Long> {

    Optional<Match> findByCompetitionIdAndHomeTeamIdAndAwayTeamIdAndMatchDate(
            Long competitionId, Long homeTeamId, Long awayTeamId, LocalDateTime matchDate);

    List<Match> findByMatchDateBetween(LocalDateTime from, LocalDateTime to);

    List<Match> findByMatchDateBetweenOrderByMatchDateAsc(LocalDateTime from, LocalDateTime to);

    List<Match> findByStatus(String status);

    List<Match> findByStatusOrderByMatchDateAsc(String status);

    @Query("SELECT m FROM Match m WHERE (m.homeTeam.id = :teamId OR m.awayTeam.id = :teamId) " +
           "AND m.matchDate < :before AND m.result IS NOT NULL ORDER BY m.matchDate DESC")
    List<Match> findLast10ByTeam(@Param("teamId") Long teamId,
                                  @Param("before") LocalDateTime before,
                                  org.springframework.data.domain.Pageable pageable);

    @Query("SELECT m FROM Match m WHERE " +
           "((m.homeTeam.id = :homeId AND m.awayTeam.id = :awayId) OR " +
           " (m.homeTeam.id = :awayId AND m.awayTeam.id = :homeId)) " +
           "AND m.matchDate < :before AND m.result IS NOT NULL ORDER BY m.matchDate DESC")
    List<Match> findH2HMatches(@Param("homeId") Long homeId,
                                @Param("awayId") Long awayId,
                                @Param("before") LocalDateTime before,
                                org.springframework.data.domain.Pageable pageable);
}
