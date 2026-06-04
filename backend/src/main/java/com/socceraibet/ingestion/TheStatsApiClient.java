package com.socceraibet.ingestion;

import com.socceraibet.domain.Match;
import com.socceraibet.domain.Odds;
import com.socceraibet.repository.MatchRepository;
import com.socceraibet.repository.OddsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.util.retry.Retry;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Client for https://api.thestatsapi.com/api (TheStatsAPI / Football Data API).
 * Authentication: Authorization: Bearer <token>
 *
 * Primary responsibilities:
 *  1. Fetch pre-match bookmaker odds (Pinnacle / Bet365) for upcoming fixtures
 *     and persist them to the odds table.
 *  2. Fetch post-match xG stats for recently finished matches and update
 *     the corresponding odds rows with closing-line data.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TheStatsApiClient {

    private final WebClient.Builder webClientBuilder;
    private final MatchRepository matchRepo;
    private final OddsRepository oddsRepo;

    @Value("${app.football-data.key}")
    private String apiKey;

    @Value("${app.football-data.base-url}")
    private String baseUrl;

    // -------------------------------------------------------------------
    // Public sync entry-points
    // -------------------------------------------------------------------

    /**
     * Fetch upcoming fixtures from TheStatsAPI, match them against our DB
     * (by normalised team name + date), and store bookmaker odds for each
     * where the API reports odds_available=true.
     */
    @Transactional
    public void syncOddsForUpcomingMatches() {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("TheStatsAPI key not configured — skipping odds sync");
            return;
        }

        WebClient client = buildClient();

        LocalDate today = LocalDate.now();
        LocalDate horizon = today.plusDays(14);

        // Retrieve all scheduled API matches for the next two weeks
        List<Map<String, Object>> apiMatches = fetchMatches(client, "scheduled",
                today.toString(), horizon.toString());
        if (apiMatches == null || apiMatches.isEmpty()) {
            log.info("No scheduled matches returned by TheStatsAPI");
            return;
        }

        // Build lookup: normalised(homeTeam + awayTeam) -> API match object
        Map<String, Map<String, Object>> apiLookup = buildMatchLookup(apiMatches);

        // Our DB: upcoming scheduled matches
        List<Match> dbMatches = matchRepo.findByMatchDateBetweenOrderByMatchDateAsc(
                today.atStartOfDay(), horizon.atTime(23, 59));

        int oddsStored = 0;
        for (Match dbMatch : dbMatches) {
            try {
                String key = teamKey(dbMatch.getHomeTeam().getName(),
                        dbMatch.getAwayTeam().getName());
                Map<String, Object> apiMatch = apiLookup.get(key);
                if (apiMatch == null) continue;

                Boolean oddsAvailable = (Boolean) apiMatch.get("odds_available");
                if (!Boolean.TRUE.equals(oddsAvailable)) continue;

                String statsApiId = (String) apiMatch.get("id");
                oddsStored += fetchAndSaveOdds(client, dbMatch, statsApiId, false);
            } catch (Exception e) {
                log.debug("Odds sync skipped for match {}: {}", dbMatch.getId(), e.getMessage());
            }
        }
        log.info("Odds sync complete — {} records stored", oddsStored);
    }

    /**
     * Fetch closing-line odds for recently finished matches and persist them
     * with isClosing=true so the EV calculator can compare pre- vs. closing.
     */
    @Transactional
    public void syncClosingOddsForFinishedMatches() {
        if (apiKey == null || apiKey.isBlank()) return;

        WebClient client = buildClient();

        LocalDate yesterday = LocalDate.now().minusDays(1);
        LocalDate threeDaysAgo = LocalDate.now().minusDays(3);

        List<Map<String, Object>> apiMatches = fetchMatches(client, "finished",
                threeDaysAgo.toString(), yesterday.toString());
        if (apiMatches == null || apiMatches.isEmpty()) return;

        Map<String, Map<String, Object>> apiLookup = buildMatchLookup(apiMatches);

        List<Match> dbMatches = matchRepo.findByMatchDateBetweenOrderByMatchDateAsc(
                threeDaysAgo.atStartOfDay(), yesterday.atTime(23, 59));

        for (Match dbMatch : dbMatches) {
            try {
                String key = teamKey(dbMatch.getHomeTeam().getName(),
                        dbMatch.getAwayTeam().getName());
                Map<String, Object> apiMatch = apiLookup.get(key);
                if (apiMatch == null) continue;

                Boolean oddsAvailable = (Boolean) apiMatch.get("odds_available");
                if (!Boolean.TRUE.equals(oddsAvailable)) continue;

                String statsApiId = (String) apiMatch.get("id");
                fetchAndSaveOdds(client, dbMatch, statsApiId, true);
            } catch (Exception e) {
                log.debug("Closing-odds sync skipped for match {}: {}", dbMatch.getId(), e.getMessage());
            }
        }
    }

    // -------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------

    private WebClient buildClient() {
        return webClientBuilder
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> fetchMatches(WebClient client,
                                                   String status,
                                                   String dateFrom,
                                                   String dateTo) {
        try {
            Map<String, Object> response = client.get()
                    .uri(u -> u.path("/football/matches")
                            .queryParam("status", status)
                            .queryParam("date_from", dateFrom)
                            .queryParam("date_to", dateTo)
                            .queryParam("per_page", 100)
                            .build())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .retryWhen(Retry.backoff(3, Duration.ofSeconds(2)))
                    .block();

            if (response == null) return null;
            return (List<Map<String, Object>>) response.get("data");
        } catch (WebClientResponseException e) {
            log.error("TheStatsAPI /matches request failed: {} {}", e.getStatusCode(), e.getResponseBodyAsString());
            return null;
        } catch (Exception e) {
            log.error("TheStatsAPI /matches request error: {}", e.getMessage());
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private int fetchAndSaveOdds(WebClient client, Match dbMatch, String statsApiId, boolean isClosing) {
        try {
            Map<String, Object> response = client.get()
                    .uri("/football/matches/{id}/odds", statsApiId)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .retryWhen(Retry.backoff(2, Duration.ofSeconds(1)))
                    .block();

            if (response == null) return 0;
            Map<String, Object> oddsData = (Map<String, Object>) response.get("data");
            if (oddsData == null) return 0;

            List<Map<String, Object>> bookmakers =
                    (List<Map<String, Object>>) oddsData.get("bookmakers");
            if (bookmakers == null) return 0;

            int saved = 0;
            for (Map<String, Object> bm : bookmakers) {
                String bookmakerName = (String) bm.get("bookmaker");
                Map<String, Object> markets = (Map<String, Object>) bm.get("markets");
                if (markets == null) continue;

                Map<String, Object> matchOdds = (Map<String, Object>) markets.get("match_odds");
                if (matchOdds == null) continue;

                BigDecimal homeOdds = extractLastSeen(matchOdds, "home");
                BigDecimal drawOdds = extractLastSeen(matchOdds, "draw");
                BigDecimal awayOdds = extractLastSeen(matchOdds, "away");
                if (homeOdds == null || drawOdds == null || awayOdds == null) continue;

                // Skip if already recorded for this exact combination
                if (oddsRepo.findByMatchIdAndBookmakerAndIsClosing(
                        dbMatch.getId(), bookmakerName, isClosing).isPresent()) {
                    continue;
                }

                BigDecimal bttsYes = null;
                BigDecimal bttsNo = null;
                Map<String, Object> btts = (Map<String, Object>) markets.get("btts");
                if (btts != null) {
                    bttsYes = extractLastSeen(btts, "yes");
                    bttsNo = extractLastSeen(btts, "no");
                }

                BigDecimal over25 = null;
                BigDecimal under25 = null;
                Map<String, Object> totalGoals = (Map<String, Object>) markets.get("total_goals");
                if (totalGoals != null) {
                    Map<String, Object> line25 = (Map<String, Object>) totalGoals.get("2.5");
                    if (line25 != null) {
                        over25 = extractLastSeen((Map<String, Object>) line25.get("over"), null);
                        under25 = extractLastSeen((Map<String, Object>) line25.get("under"), null);
                    }
                }

                Odds odds = Odds.builder()
                        .match(dbMatch)
                        .bookmaker(bookmakerName)
                        .homeOdds(homeOdds)
                        .drawOdds(drawOdds)
                        .awayOdds(awayOdds)
                        .bttsYesOdds(bttsYes)
                        .bttsNoOdds(bttsNo)
                        .over25Odds(over25)
                        .under25Odds(under25)
                        .isClosing(isClosing)
                        .recordedAt(LocalDateTime.now())
                        .build();

                oddsRepo.save(odds);
                saved++;
                log.debug("Saved {} odds (closing={}) for match {}", bookmakerName, isClosing, dbMatch.getId());
            }
            return saved;
        } catch (WebClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                log.debug("No odds found for statsApiId {}", statsApiId);
            } else {
                log.warn("Odds fetch failed for {}: {}", statsApiId, e.getStatusCode());
            }
            return 0;
        } catch (Exception e) {
            log.warn("Odds fetch error for match {}: {}", dbMatch.getId(), e.getMessage());
            return 0;
        }
    }

    /**
     * Builds a lookup map keyed by normalised(homeTeam + "|" + awayTeam).
     * Normalisation strips accents and non-alphanumeric chars for fuzzy matching.
     */
    @SuppressWarnings("unchecked")
    private Map<String, Map<String, Object>> buildMatchLookup(List<Map<String, Object>> apiMatches) {
        Map<String, Map<String, Object>> lookup = new HashMap<>();
        for (Map<String, Object> m : apiMatches) {
            try {
                Map<String, Object> home = (Map<String, Object>) m.get("home_team");
                Map<String, Object> away = (Map<String, Object>) m.get("away_team");
                if (home == null || away == null) continue;
                String key = teamKey((String) home.get("name"), (String) away.get("name"));
                lookup.put(key, m);
            } catch (Exception ignored) {
                // skip malformed entries
            }
        }
        return lookup;
    }

    /** Normalise a team name: lowercase, remove non-alphanumerics. */
    private String teamKey(String home, String away) {
        return normalise(home) + "|" + normalise(away);
    }

    private String normalise(String s) {
        if (s == null) return "";
        // Remove accents via unicode normalisation, then strip non-alphanumerics
        String ascii = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return ascii.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    /**
     * Extract the "last_seen" decimal odds from a market side map.
     * Accepts either { "last_seen": "1.810" } or the map itself when key is null
     * (used when the caller already narrowed to the over/under sub-map).
     */
    @SuppressWarnings("unchecked")
    private BigDecimal extractLastSeen(Map<String, Object> market, String sideKey) {
        try {
            Map<String, Object> side = (sideKey != null)
                    ? (Map<String, Object>) market.get(sideKey)
                    : market;
            if (side == null) return null;
            String val = (String) side.get("last_seen");
            if (val == null) return null;
            return new BigDecimal(val);
        } catch (Exception e) {
            return null;
        }
    }
}
