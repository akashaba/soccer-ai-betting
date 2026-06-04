package com.socceraibet.ingestion;

import com.socceraibet.domain.*;
import com.socceraibet.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApiFootballClient {

    private final WebClient.Builder webClientBuilder;
    private final CompetitionRepository competitionRepo;
    private final TeamRepository teamRepo;
    private final MatchRepository matchRepo;
    private final OddsRepository oddsRepo;

    @Value("${app.api-football.key}")
    private String apiKey;

    @Value("${app.api-football.base-url}")
    private String baseUrl;

    // League IDs for API-Football
    private static final Map<String, Integer> LEAGUE_IDS = Map.of(
            "E0", 39,   // Premier League
            "E1", 40,   // Championship
            "SP1", 140, // La Liga
            "D1", 78,   // Bundesliga
            "I1", 135,  // Serie A
            "F1", 61,   // Ligue 1
            "N1", 88,   // Eredivisie
            "P1", 94    // Primeira Liga
    );

    public void syncUpcomingFixtures() {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("API-Football key not configured, skipping sync");
            return;
        }
        WebClient client = webClientBuilder.baseUrl(baseUrl)
                .defaultHeader("x-rapidapi-key", apiKey)
                .build();

        LEAGUE_IDS.forEach((code, leagueId) -> {
            try {
                fetchAndSaveFixtures(client, code, leagueId);
            } catch (Exception e) {
                log.error("Failed to sync fixtures for league {}: {}", code, e.getMessage());
            }
        });
    }

    @SuppressWarnings("unchecked")
    private void fetchAndSaveFixtures(WebClient client, String leagueCode, int leagueId) {
        Map<String, Object> response = client.get()
                .uri("/fixtures?league={id}&next=20", leagueId)
                .retrieve()
                .bodyToMono(Map.class)
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(2)))
                .block();

        if (response == null) return;
        List<Map<String, Object>> fixtures = (List<Map<String, Object>>) response.get("response");
        if (fixtures == null) return;

        Competition competition = competitionRepo.findByCode(leagueCode).orElse(null);
        if (competition == null) return;

        for (Map<String, Object> fixture : fixtures) {
            try {
                Map<String, Object> fixtureData = (Map<String, Object>) fixture.get("fixture");
                Map<String, Object> teams = (Map<String, Object>) fixture.get("teams");
                Map<String, Object> homeTeamData = (Map<String, Object>) teams.get("home");
                Map<String, Object> awayTeamData = (Map<String, Object>) teams.get("away");

                String homeTeamName = (String) homeTeamData.get("name");
                String awayTeamName = (String) awayTeamData.get("name");
                String dateStr = (String) fixtureData.get("date");
                LocalDateTime matchDate = LocalDateTime.parse(dateStr.substring(0, 19));

                Team homeTeam = teamRepo.findByNameAndCompetitionId(homeTeamName, competition.getId())
                        .orElseGet(() -> teamRepo.save(Team.builder().name(homeTeamName).competition(competition).build()));
                Team awayTeam = teamRepo.findByNameAndCompetitionId(awayTeamName, competition.getId())
                        .orElseGet(() -> teamRepo.save(Team.builder().name(awayTeamName).competition(competition).build()));

                matchRepo.findByCompetitionIdAndHomeTeamIdAndAwayTeamIdAndMatchDate(
                        competition.getId(), homeTeam.getId(), awayTeam.getId(), matchDate)
                        .orElseGet(() -> matchRepo.save(Match.builder()
                                .competition(competition)
                                .homeTeam(homeTeam)
                                .awayTeam(awayTeam)
                                .matchDate(matchDate)
                                .status("SCHEDULED")
                                .build()));

            } catch (Exception e) {
                log.debug("Error processing fixture: {}", e.getMessage());
            }
        }
    }

    public void syncOdds() {
        log.debug("Odds sync via API-Football (stub — extend as needed)");
    }

    public void syncRecentResults() {
        log.debug("Results sync via API-Football (stub — extend as needed)");
    }
}
