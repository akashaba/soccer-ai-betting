package com.socceraibet.repository;

import com.socceraibet.domain.H2HFeature;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface H2HFeatureRepository extends JpaRepository<H2HFeature, Long> {
    Optional<H2HFeature> findByMatchId(Long matchId);
}
