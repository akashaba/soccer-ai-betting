package com.socceraibet.repository;

import com.socceraibet.domain.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, Long> {
    Optional<Team> findByNameAndCompetitionId(String name, Long competitionId);
    Optional<Team> findByName(String name);
}
