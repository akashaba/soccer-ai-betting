package com.socceraibet.repository;

import com.socceraibet.domain.TeamMatchFeature;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TeamMatchFeatureRepository extends JpaRepository<TeamMatchFeature, Long> {
    Optional<TeamMatchFeature> findByMatchIdAndTeamId(Long matchId, Long teamId);
}
