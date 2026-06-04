package com.socceraibet.controller;

import com.socceraibet.dto.DashboardDto;
import com.socceraibet.dto.MatchDto;
import com.socceraibet.repository.MatchRepository;
import com.socceraibet.service.BankrollService;
import com.socceraibet.service.EVCalculatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final BankrollService bankrollService;
    private final EVCalculatorService evCalculator;
    private final MatchRepository matchRepo;

    @GetMapping
    public DashboardDto getDashboard() {
        LocalDateTime now = LocalDateTime.now();

        List<MatchDto> upcoming = matchRepo.findByMatchDateBetween(now, now.plusDays(7))
                .stream()
                .limit(10)
                .map(m -> com.socceraibet.dto.MatchDto.builder()
                        .id(m.getId())
                        .homeTeamName(m.getHomeTeam().getName())
                        .awayTeamName(m.getAwayTeam().getName())
                        .competition(m.getCompetition().getName())
                        .matchDate(m.getMatchDate())
                        .status(m.getStatus())
                        .build())
                .toList();

        return DashboardDto.builder()
                .bankroll(bankrollService.getCurrentBankroll())
                .totalRoi(bankrollService.getTotalRoi())
                .winRate(bankrollService.getWinRate())
                .totalProfit(bankrollService.getCurrentBankroll()
                        .subtract(java.math.BigDecimal.valueOf(1000)))
                .bankrollChange30d(0.0)
                .roiChange30d(0.0)
                .winRateChange30d(0.0)
                .profitChange30d(0.0)
                .upcomingMatches(upcoming)
                .topValueBets(evCalculator.getTopValueBets(0))
                .recentBets(bankrollService.getAllBets().stream().limit(5).toList())
                .build();
    }
}
