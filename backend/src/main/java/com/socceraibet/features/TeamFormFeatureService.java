package com.socceraibet.features;

import com.socceraibet.domain.Match;
import com.socceraibet.domain.TeamMatchFeature;
import com.socceraibet.repository.MatchRepository;
import com.socceraibet.repository.TeamMatchFeatureRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TeamFormFeatureService {

    private final MatchRepository matchRepo;
    private final TeamMatchFeatureRepository featureRepo;

    @Transactional
    public TeamMatchFeature computeAndSave(Long matchId, Long teamId, boolean isHome, java.time.LocalDateTime matchDate) {
        List<Match> last10 = matchRepo.findLast10ByTeam(teamId, matchDate, PageRequest.of(0, 10));

        int n = last10.size();
        int wins = 0, draws = 0, losses = 0;
        int goalsScored = 0, goalsConceded = 0;
        int cleanSheets = 0, failedToScore = 0;
        int over15 = 0, over25 = 0, over35 = 0, over45 = 0;
        int btts = 0, scoredFirst = 0, concededFirst = 0;
        int firstHalfGoal = 0, secondHalfGoal = 0;
        int winBy2Plus = 0, loseBy2Plus = 0;

        for (Match m : last10) {
            boolean teamIsHome = m.getHomeTeam().getId().equals(teamId);
            int scored = teamIsHome ? safe(m.getHomeScore()) : safe(m.getAwayScore());
            int conceded = teamIsHome ? safe(m.getAwayScore()) : safe(m.getHomeScore());
            int total = scored + conceded;

            goalsScored += scored;
            goalsConceded += conceded;

            String result = m.getResult();
            if ("H".equals(result)) { if (teamIsHome) wins++; else losses++; }
            else if ("A".equals(result)) { if (!teamIsHome) wins++; else losses++; }
            else if ("D".equals(result)) draws++;

            if (conceded == 0) cleanSheets++;
            if (scored == 0) failedToScore++;
            if (total > 1) over15++;
            if (total > 2) over25++;
            if (total > 3) over35++;
            if (total > 4) over45++;
            if (scored > 0 && conceded > 0) btts++;

            // Half-time proxies (if halftime data available)
            int htScored = teamIsHome ? safe(m.getHthg()) : safe(m.getHtag());
            int htConceded = teamIsHome ? safe(m.getHtag()) : safe(m.getHthg());
            if (htScored > 0) { scoredFirst++; firstHalfGoal++; }
            if (htConceded > 0) concededFirst++;
            if (scored - htScored > 0) secondHalfGoal++;

            int diff = scored - conceded;
            if (diff >= 2) winBy2Plus++;
            if (diff <= -2) loseBy2Plus++;
        }

        BigDecimal avgScored = n > 0 ? bd(goalsScored, n) : BigDecimal.ZERO;
        BigDecimal avgConceded = n > 0 ? bd(goalsConceded, n) : BigDecimal.ZERO;

        TeamMatchFeature f = featureRepo.findByMatchIdAndTeamId(matchId, teamId)
                .orElse(TeamMatchFeature.builder().build());

        f.setMatchId(matchId);
        f.setTeamId(teamId);
        f.setIsHome(isHome);
        f.setMatchesPlayedLast10(n);
        f.setWinsLast10(wins);
        f.setDrawsLast10(draws);
        f.setLossesLast10(losses);
        f.setGoalsScoredLast10(goalsScored);
        f.setGoalsConcededLast10(goalsConceded);
        f.setAvgGoalsScored(avgScored);
        f.setAvgGoalsConceded(avgConceded);
        f.setCleanSheets(cleanSheets);
        f.setFailedToScore(failedToScore);
        f.setOver15Rate(rate(over15, n));
        f.setOver25Rate(rate(over25, n));
        f.setOver35Rate(rate(over35, n));
        f.setOver45Rate(rate(over45, n));
        f.setBttsRate(rate(btts, n));
        f.setScoredFirstRate(rate(scoredFirst, n));
        f.setConcededFirstRate(rate(concededFirst, n));
        f.setFirstHalfGoalRate(rate(firstHalfGoal, n));
        f.setSecondHalfGoalRate(rate(secondHalfGoal, n));
        f.setWinBy2PlusRate(rate(winBy2Plus, n));
        f.setLoseBy2PlusRate(rate(loseBy2Plus, n));

        return featureRepo.save(f);
    }

    private int safe(Integer v) { return v == null ? 0 : v; }
    private BigDecimal bd(int num, int den) {
        return BigDecimal.valueOf(num).divide(BigDecimal.valueOf(den), 4, RoundingMode.HALF_UP);
    }
    private BigDecimal rate(int count, int total) {
        if (total == 0) return BigDecimal.ZERO;
        return bd(count, total);
    }
}
