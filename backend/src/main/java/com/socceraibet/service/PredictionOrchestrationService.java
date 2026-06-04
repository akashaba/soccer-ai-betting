package com.socceraibet.service;

import com.socceraibet.domain.*;
import com.socceraibet.dto.PredictionDto;
import com.socceraibet.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class PredictionOrchestrationService {

    private final MatchRepository matchRepo;
    private final TeamMatchFeatureRepository teamFeatureRepo;
    private final H2HFeatureRepository h2hFeatureRepo;
    private final MarketPredictionRepository marketPredRepo;
    private final WebClient.Builder webClientBuilder;
    private final EVCalculatorService evCalculator;

    @Value("${app.ml-service.url}")
    private String mlServiceUrl;

    @Transactional
    public PredictionDto predictMatch(Long matchId) {
        Match match = matchRepo.findById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + matchId));

        Map<String, Object> features = buildFeatureMap(matchId, match);

        Map<String, Object> response = callMlService(features, matchId);
        if (response == null) return buildFallbackPrediction(matchId);

        double[] result1x2 = extractProbs(response, "result_1x2");
        double homeWin = result1x2.length > 0 ? result1x2[0] : 1.0 / 3;
        double draw    = result1x2.length > 1 ? result1x2[1] : 1.0 / 3;
        double awayWin = result1x2.length > 2 ? result1x2[2] : 1.0 / 3;
        double confidence = Math.max(Math.max(homeWin, draw), awayWin);

        saveMarketPredictions(matchId, match, response, homeWin, draw, awayWin);

        return PredictionDto.builder()
                .matchId(matchId)
                .homeWinProbability(homeWin)
                .drawProbability(draw)
                .awayWinProbability(awayWin)
                .confidence(confidence)
                .modelVersion("xgb-v1")
                .build();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> callMlService(Map<String, Object> features, Long matchId) {
        try {
            Map<String, Object> req = new HashMap<>();
            req.put("match_id", matchId);
            req.put("features", features);

            return webClientBuilder.baseUrl(mlServiceUrl).build()
                    .post().uri("/predict")
                    .bodyValue(req)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (Exception e) {
            log.warn("ML service unavailable for match {}: {}", matchId, e.getMessage());
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private double[] extractProbs(Map<String, Object> response, String key) {
        Object val = response.get(key);
        if (!(val instanceof Map)) return new double[0];
        List<Number> probs = (List<Number>) ((Map<?, ?>) val).get("probabilities");
        if (probs == null) return new double[0];
        double[] arr = new double[probs.size()];
        for (int i = 0; i < probs.size(); i++) arr[i] = probs.get(i).doubleValue();
        return arr;
    }

    private Map<String, Object> buildFeatureMap(Long matchId, Match match) {
        Map<String, Object> f = new HashMap<>();

        teamFeatureRepo.findByMatchIdAndTeamId(matchId, match.getHomeTeam().getId()).ifPresent(htf -> {
            f.put("h_wins_last10", safe(htf.getWinsLast10()));
            f.put("h_draws_last10", safe(htf.getDrawsLast10()));
            f.put("h_losses_last10", safe(htf.getLossesLast10()));
            f.put("h_avg_goals_scored", safeBD(htf.getAvgGoalsScored()));
            f.put("h_avg_goals_conceded", safeBD(htf.getAvgGoalsConceded()));
            f.put("h_clean_sheets", safe(htf.getCleanSheets()));
            f.put("h_failed_to_score", safe(htf.getFailedToScore()));
            f.put("h_over25_rate", safeBD(htf.getOver25Rate()));
            f.put("h_btts_rate", safeBD(htf.getBttsRate()));
            f.put("h_scored_first_rate", safeBD(htf.getScoredFirstRate()));
            f.put("h_win_by2plus_rate", safeBD(htf.getWinBy2PlusRate()));
        });

        teamFeatureRepo.findByMatchIdAndTeamId(matchId, match.getAwayTeam().getId()).ifPresent(atf -> {
            f.put("a_wins_last10", safe(atf.getWinsLast10()));
            f.put("a_draws_last10", safe(atf.getDrawsLast10()));
            f.put("a_losses_last10", safe(atf.getLossesLast10()));
            f.put("a_avg_goals_scored", safeBD(atf.getAvgGoalsScored()));
            f.put("a_avg_goals_conceded", safeBD(atf.getAvgGoalsConceded()));
            f.put("a_clean_sheets", safe(atf.getCleanSheets()));
            f.put("a_failed_to_score", safe(atf.getFailedToScore()));
            f.put("a_over25_rate", safeBD(atf.getOver25Rate()));
            f.put("a_btts_rate", safeBD(atf.getBttsRate()));
            f.put("a_scored_first_rate", safeBD(atf.getScoredFirstRate()));
            f.put("a_win_by2plus_rate", safeBD(atf.getWinBy2PlusRate()));
        });

        h2hFeatureRepo.findByMatchId(matchId).ifPresent(h2h -> {
            f.put("h2h_home_wins", safe(h2h.getHomeTeamH2hWins()));
            f.put("h2h_away_wins", safe(h2h.getAwayTeamH2hWins()));
            f.put("h2h_draws", safe(h2h.getH2hDraws()));
            f.put("h2h_avg_goals", safeBD(h2h.getH2hAvgGoals()));
            f.put("h2h_over25_rate", safeBD(h2h.getH2hOver25Rate()));
            f.put("h2h_btts_rate", safeBD(h2h.getH2hBttsRate()));
        });

        return f;
    }

    private void saveMarketPredictions(Long matchId, Match match, Map<String, Object> mlResponse,
                                        double homeWin, double draw, double awayWin) {
        // We'll stub this with the 1X2 predictions for now;
        // extend to over/under, BTTS etc. as needed
    }

    private PredictionDto buildFallbackPrediction(Long matchId) {
        return PredictionDto.builder()
                .matchId(matchId)
                .homeWinProbability(0.40)
                .drawProbability(0.25)
                .awayWinProbability(0.35)
                .confidence(0.40)
                .modelVersion("fallback")
                .build();
    }

    private double safe(Integer v) { return v == null ? 0.0 : v.doubleValue(); }
    private double safeBD(BigDecimal v) { return v == null ? 0.0 : v.doubleValue(); }
}
