package com.socceraibet.features;

import com.socceraibet.domain.H2HFeature;
import com.socceraibet.domain.Match;
import com.socceraibet.repository.H2HFeatureRepository;
import com.socceraibet.repository.MatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class H2HFeatureService {

    private final MatchRepository matchRepo;
    private final H2HFeatureRepository h2hRepo;

    @Transactional
    public H2HFeature computeAndSave(Long matchId, Long homeTeamId, Long awayTeamId, LocalDateTime matchDate) {
        List<Match> h2hMatches = matchRepo.findH2HMatches(homeTeamId, awayTeamId, matchDate, PageRequest.of(0, 10));

        int n = h2hMatches.size();
        int homeWins = 0, awayWins = 0, draws = 0, totalGoals = 0;
        int over15 = 0, over25 = 0, over35 = 0, btts = 0;
        int homeScoredFirst = 0, awayScoredFirst = 0;
        int homeWin2Plus = 0, awayWin2Plus = 0;

        for (Match m : h2hMatches) {
            int hg = safe(m.getHomeScore()), ag = safe(m.getAwayScore());
            int total = hg + ag;
            totalGoals += total;

            boolean thisHomeIsTargetHome = m.getHomeTeam().getId().equals(homeTeamId);

            if ("H".equals(m.getResult())) { if (thisHomeIsTargetHome) homeWins++; else awayWins++; }
            else if ("A".equals(m.getResult())) { if (!thisHomeIsTargetHome) homeWins++; else awayWins++; }
            else draws++;

            if (total > 1) over15++;
            if (total > 2) over25++;
            if (total > 3) over35++;
            if (hg > 0 && ag > 0) btts++;

            int htHg = safe(m.getHthg()), htAg = safe(m.getHtag());
            if (thisHomeIsTargetHome) {
                if (htHg > 0) homeScoredFirst++;
                else if (htAg > 0) awayScoredFirst++;
            } else {
                if (htAg > 0) homeScoredFirst++;
                else if (htHg > 0) awayScoredFirst++;
            }

            int diff = thisHomeIsTargetHome ? (hg - ag) : (ag - hg);
            if (diff >= 2) homeWin2Plus++;
            if (diff <= -2) awayWin2Plus++;
        }

        H2HFeature f = h2hRepo.findByMatchId(matchId).orElse(H2HFeature.builder().build());
        f.setMatchId(matchId);
        f.setHomeTeamId(homeTeamId);
        f.setAwayTeamId(awayTeamId);
        f.setH2hMatchesCount(n);
        f.setHomeTeamH2hWins(homeWins);
        f.setAwayTeamH2hWins(awayWins);
        f.setH2hDraws(draws);
        f.setH2hTotalGoals(totalGoals);
        f.setH2hAvgGoals(n > 0 ? bd(totalGoals, n) : BigDecimal.ZERO);
        f.setH2hOver15Rate(rate(over15, n));
        f.setH2hOver25Rate(rate(over25, n));
        f.setH2hOver35Rate(rate(over35, n));
        f.setH2hBttsRate(rate(btts, n));
        f.setH2hHomeScoredFirstRate(rate(homeScoredFirst, n));
        f.setH2hAwayScoredFirstRate(rate(awayScoredFirst, n));
        f.setH2hHomeWinBy2PlusRate(rate(homeWin2Plus, n));
        f.setH2hAwayWinBy2PlusRate(rate(awayWin2Plus, n));
        return h2hRepo.save(f);
    }

    private int safe(Integer v) { return v == null ? 0 : v; }
    private BigDecimal bd(int n, int d) {
        return BigDecimal.valueOf(n).divide(BigDecimal.valueOf(d), 4, RoundingMode.HALF_UP);
    }
    private BigDecimal rate(int c, int t) { return t == 0 ? BigDecimal.ZERO : bd(c, t); }
}
