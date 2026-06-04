package com.socceraibet.ingestion;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScheduledDataSync {

    private final ApiFootballClient apiFootballClient;
    private final TheStatsApiClient theStatsApiClient;

    // Every 12 hours: fixtures + odds
    @Scheduled(fixedDelay = 12 * 60 * 60 * 1000L, initialDelay = 60_000L)
    public void syncFixturesAndOdds() {
        log.info("Starting scheduled fixture + odds sync...");
        try {
            apiFootballClient.syncUpcomingFixtures();
            apiFootballClient.syncOdds();
            theStatsApiClient.syncOddsForUpcomingMatches();
            log.info("Fixture + odds sync complete.");
        } catch (Exception e) {
            log.error("Error during fixture/odds sync", e);
        }
    }

    // Every 24 hours: results + closing odds
    @Scheduled(fixedDelay = 24 * 60 * 60 * 1000L, initialDelay = 90_000L)
    public void syncResults() {
        log.info("Starting scheduled results sync...");
        try {
            apiFootballClient.syncRecentResults();
            theStatsApiClient.syncClosingOddsForFinishedMatches();
            log.info("Results sync complete.");
        } catch (Exception e) {
            log.error("Error during results sync", e);
        }
    }
}
