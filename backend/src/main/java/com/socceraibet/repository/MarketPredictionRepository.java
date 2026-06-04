package com.socceraibet.repository;

import com.socceraibet.domain.MarketPrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface MarketPredictionRepository extends JpaRepository<MarketPrediction, Long> {
    List<MarketPrediction> findByMatchId(Long matchId);

    @Query("SELECT mp FROM MarketPrediction mp WHERE mp.valueEdge >= :minEdge ORDER BY mp.valueEdge DESC")
    List<MarketPrediction> findValueBets(@Param("minEdge") BigDecimal minEdge);
}
