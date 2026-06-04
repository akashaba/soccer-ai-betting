package com.socceraibet.controller;

import com.socceraibet.domain.Match;
import com.socceraibet.dto.MatchDto;
import com.socceraibet.dto.MarketPredictionDto;
import com.socceraibet.dto.PredictionDto;
import com.socceraibet.repository.MarketPredictionRepository;
import com.socceraibet.repository.MatchRepository;
import com.socceraibet.repository.PredictionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {

    private final MatchRepository matchRepo;
    private final PredictionRepository predRepo;
    private final MarketPredictionRepository marketPredRepo;

    @GetMapping("/upcoming")
    public List<MatchDto> getUpcoming(
            @RequestParam(defaultValue = "7") int days) {
        LocalDateTime now = LocalDateTime.now();
        return matchRepo.findByMatchDateBetweenOrderByMatchDateAsc(now, now.plusDays(days))
                .stream().map(this::toDto).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<MatchDto> getById(@PathVariable Long id) {
        return matchRepo.findById(id)
                .map(m -> ResponseEntity.ok(toDetailDto(m)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/recent")
    public List<MatchDto> getRecent(@RequestParam(defaultValue = "14") int days) {
        LocalDateTime now = LocalDateTime.now();
        return matchRepo.findByMatchDateBetweenOrderByMatchDateAsc(now.minusDays(days), now)
                .stream().map(this::toDto).toList();
    }

    private MatchDto toDto(Match m) {
        return MatchDto.builder()
                .id(m.getId())
                .homeTeamName(m.getHomeTeam().getName())
                .awayTeamName(m.getAwayTeam().getName())
                .competition(m.getCompetition().getName())
                .season(m.getSeason())
                .matchDate(m.getMatchDate())
                .status(m.getStatus())
                .homeScore(m.getHomeScore())
                .awayScore(m.getAwayScore())
                .result(m.getResult())
                .build();
    }

    private MatchDto toDetailDto(Match m) {
        PredictionDto predDto = predRepo.findByMatchId(m.getId())
                .map(p -> PredictionDto.builder()
                        .matchId(m.getId())
                        .homeWinProbability(toDouble(p.getHomeWinProbability()))
                        .drawProbability(toDouble(p.getDrawProbability()))
                        .awayWinProbability(toDouble(p.getAwayWinProbability()))
                        .confidence(toDouble(p.getConfidence()))
                        .modelVersion(p.getModelVersion())
                        .build())
                .orElse(null);

        List<MarketPredictionDto> markets = marketPredRepo.findByMatchId(m.getId()).stream()
                .map(mp -> MarketPredictionDto.builder()
                        .id(mp.getId())
                        .matchId(mp.getMatch().getId())
                        .marketType(mp.getMarketType())
                        .selection(mp.getSelection())
                        .modelProbability(mp.getModelProbability())
                        .bookmakerOdds(mp.getBookmakerOdds())
                        .impliedProbability(mp.getImpliedProbability())
                        .valueEdge(mp.getValueEdge())
                        .confidence(mp.getConfidence())
                        .build())
                .toList();

        return MatchDto.builder()
                .id(m.getId())
                .homeTeamName(m.getHomeTeam().getName())
                .awayTeamName(m.getAwayTeam().getName())
                .competition(m.getCompetition().getName())
                .season(m.getSeason())
                .matchDate(m.getMatchDate())
                .status(m.getStatus())
                .homeScore(m.getHomeScore())
                .awayScore(m.getAwayScore())
                .result(m.getResult())
                .prediction(predDto)
                .markets(markets)
                .build();
    }

    private Double toDouble(BigDecimal value) {
        return value == null ? null : value.doubleValue();
    }
}
