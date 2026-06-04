package com.socceraibet.features;

import com.socceraibet.domain.Match;
import com.socceraibet.repository.MatchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FeatureOrchestrator {

    private final MatchRepository matchRepo;
    private final TeamFormFeatureService teamFormService;
    private final H2HFeatureService h2hService;

    /**
     * Run on startup and every 6 hours for upcoming matches missing features.
     */
    @Scheduled(fixedDelay = 6 * 60 * 60 * 1000L, initialDelay = 120_000L)
    @Transactional
    public void computeMissingFeatures() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime horizon = now.plusDays(7);
        List<Match> upcoming = matchRepo.findByMatchDateBetweenOrderByMatchDateAsc(now, horizon);
        log.info("Computing features for {} upcoming matches", upcoming.size());

        int computed = computeFeatures(upcoming);
        log.info("Feature computation complete. Computed {} matches", computed);
    }

    @Transactional
    public int computeHistoricalFeatures() {
        List<Match> finished = matchRepo.findByStatusOrderByMatchDateAsc("FINISHED");
        log.info("Computing historical features for {} finished matches", finished.size());
        int computed = computeFeatures(finished);
        log.info("Historical feature computation complete. Computed {} matches", computed);
        return computed;
    }

    private int computeFeatures(List<Match> matches) {
        int computed = 0;
        for (Match m : matches) {
            try {
                teamFormService.computeAndSave(m.getId(), m.getHomeTeam().getId(), true, m.getMatchDate());
                teamFormService.computeAndSave(m.getId(), m.getAwayTeam().getId(), false, m.getMatchDate());
                h2hService.computeAndSave(m.getId(), m.getHomeTeam().getId(), m.getAwayTeam().getId(), m.getMatchDate());
                computed++;
            } catch (Exception e) {
                log.error("Feature computation error for match {}: {}", m.getId(), e.getMessage());
            }
        }
        return computed;
    }
}
