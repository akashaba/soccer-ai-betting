package com.socceraibet.repository;

import com.socceraibet.domain.Bet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;

public interface BetRepository extends JpaRepository<Bet, Long> {
    List<Bet> findAllByOrderByPlacedAtDesc();
    Page<Bet> findAllByOrderByPlacedAtDesc(Pageable pageable);

    @Query("SELECT COALESCE(SUM(b.profit), 0) FROM Bet b WHERE b.result IN ('WIN', 'LOSS')")
    BigDecimal calculateTotalProfit();

    @Query("SELECT COUNT(b) FROM Bet b WHERE b.result = 'WIN'")
    long countWins();

    @Query("SELECT COUNT(b) FROM Bet b WHERE b.result IN ('WIN', 'LOSS')")
    long countSettled();

    @Query("SELECT COALESCE(SUM(b.stake), 0) FROM Bet b WHERE b.result IN ('WIN', 'LOSS')")
    BigDecimal sumTotalStake();

    List<Bet> findByResult(String result);
}
