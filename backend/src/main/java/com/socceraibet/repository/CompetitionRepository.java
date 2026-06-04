package com.socceraibet.repository;

import com.socceraibet.domain.Competition;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CompetitionRepository extends JpaRepository<Competition, Long> {
    Optional<Competition> findByCode(String code);
    Optional<Competition> findByName(String name);
}
