package com.socceraibet.ingestion;

import com.opencsv.CSVReader;
import com.socceraibet.domain.*;
import com.socceraibet.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileReader;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Slf4j
public class HistoricalDataImporter {

    private final CompetitionRepository competitionRepo;
    private final TeamRepository teamRepo;
    private final MatchRepository matchRepo;
    private final OddsRepository oddsRepo;

    @Value("${app.historical.csv-path}")
    private String csvBasePath;

    // Maps league CSV folder codes to competition details
    private static final Map<String, String[]> LEAGUE_MAP = Map.of(
            "E0", new String[]{"English Premier League", "England", "E0"},
            "E1", new String[]{"English Championship", "England", "E1"},
            "SP1", new String[]{"La Liga", "Spain", "SP1"},
            "D1", new String[]{"Bundesliga", "Germany", "D1"},
            "I1", new String[]{"Serie A", "Italy", "I1"},
            "F1", new String[]{"Ligue 1", "France", "F1"},
            "N1", new String[]{"Eredivisie", "Netherlands", "N1"},
            "P1", new String[]{"Primeira Liga", "Portugal", "P1"}
    );

    private static final List<String> LEAGUE_CODES = LEAGUE_MAP.keySet().stream()
            .sorted(Comparator.comparingInt(String::length).reversed())
            .toList();

    @Transactional
    public int importAll() {
        int total = 0;
        Path base = Paths.get(csvBasePath);
        if (!Files.exists(base)) {
            log.warn("CSV base path does not exist: {}", csvBasePath);
            return 0;
        }
        try (Stream<Path> files = Files.walk(base, 2)) {
            List<Path> csvFiles = files.filter(p -> p.toString().endsWith(".csv")).toList();
            for (Path csv : csvFiles) {
                total += importFile(csv);
            }
        } catch (Exception e) {
            log.error("Error walking CSV directory", e);
        }
        log.info("Historical import complete. Total rows processed: {}", total);
        return total;
    }

    @Transactional
    public int importFile(Path csvFile) {
        String filename = csvFile.getFileName().toString(); // e.g. E0.csv or season_E0_2324.csv
        String leagueCode = detectLeagueCode(filename);
        String filenameSeason = detectSeason(filename);

        if (leagueCode == null) {
            log.warn("Could not determine league code for {}", filename);
            return 0;
        }

        Competition competition = ensureCompetition(leagueCode);
        int count = 0;

        try (CSVReader reader = new CSVReader(new FileReader(csvFile.toFile()))) {
            String[] headers = reader.readNext();
            if (headers == null) return 0;
            Map<String, Integer> idx = buildIndex(headers);

            String[] row;
            while ((row = reader.readNext()) != null) {
                if (row.length < 5) continue;
                try {
                    if (processRow(row, idx, competition, filenameSeason)) {
                        count++;
                    }
                } catch (Exception e) {
                    log.debug("Skipping malformed row in {}: {}", filename, e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Failed to read CSV: {}", csvFile, e);
        }

        log.info("Imported {} rows from {}", count, filename);
        return count;
    }

    private boolean processRow(String[] row, Map<String, Integer> idx,
                               Competition competition, String filenameSeason) {
        String homeTeamName = get(row, idx, "HomeTeam");
        String awayTeamName = get(row, idx, "AwayTeam");
        String dateStr = get(row, idx, "Date");

        if (homeTeamName == null || awayTeamName == null || dateStr == null) return false;

        homeTeamName = normalizeTeamName(homeTeamName);
        awayTeamName = normalizeTeamName(awayTeamName);

        Team homeTeam = ensureTeam(homeTeamName, competition);
        Team awayTeam = ensureTeam(awayTeamName, competition);
        LocalDateTime matchDate = parseDate(dateStr);
        String season = filenameSeason != null ? filenameSeason : deriveSeason(matchDate.toLocalDate());

        Optional<Match> existing = matchRepo.findByCompetitionIdAndHomeTeamIdAndAwayTeamIdAndMatchDate(
                competition.getId(), homeTeam.getId(), awayTeam.getId(), matchDate);

        Match match = existing.orElseGet(Match::new);
        match.setCompetition(competition);
        match.setHomeTeam(homeTeam);
        match.setAwayTeam(awayTeam);
        match.setMatchDate(matchDate);
        match.setSeason(season);
        match.setStatus("FINISHED");

        Integer fthg = parseInt(row, idx, "FTHG");
        Integer ftag = parseInt(row, idx, "FTAG");
        match.setHomeScore(fthg);
        match.setAwayScore(ftag);
        match.setHthg(parseInt(row, idx, "HTHG"));
        match.setHtag(parseInt(row, idx, "HTAG"));
        match.setHtr(get(row, idx, "HTR"));
        match.setHs(parseInt(row, idx, "HS"));
        match.setAsShots(parseInt(row, idx, "AS"));
        match.setHst(parseInt(row, idx, "HST"));
        match.setAst(parseInt(row, idx, "AST"));
        match.setHf(parseInt(row, idx, "HF"));
        match.setAf(parseInt(row, idx, "AF"));
        match.setHc(parseInt(row, idx, "HC"));
        match.setAc(parseInt(row, idx, "AC"));
        match.setHy(parseInt(row, idx, "HY"));
        match.setAy(parseInt(row, idx, "AY"));
        match.setHr(parseInt(row, idx, "HR"));
        match.setAr(parseInt(row, idx, "AR"));

        String ftr = get(row, idx, "FTR");
        match.setResult(ftr);

        match = matchRepo.save(match);

        saveB365Odds(row, idx, match);

        return true;
    }

    private void saveB365Odds(String[] row, Map<String, Integer> idx, Match match) {
        BigDecimal closingHome = parseBD(row, idx, "B365CH");
        BigDecimal closingDraw = parseBD(row, idx, "B365CD");
        BigDecimal closingAway = parseBD(row, idx, "B365CA");
        BigDecimal closingOver25 = parseBD(row, idx, "B365C>2.5");
        BigDecimal closingUnder25 = parseBD(row, idx, "B365C<2.5");
        boolean isClosing = closingHome != null || closingDraw != null || closingAway != null
                || closingOver25 != null || closingUnder25 != null;

        BigDecimal home = closingHome != null ? closingHome : parseBD(row, idx, "B365H");
        BigDecimal draw = closingDraw != null ? closingDraw : parseBD(row, idx, "B365D");
        BigDecimal away = closingAway != null ? closingAway : parseBD(row, idx, "B365A");
        BigDecimal over25 = closingOver25 != null ? closingOver25 : parseBD(row, idx, "B365>2.5");
        BigDecimal under25 = closingUnder25 != null ? closingUnder25 : parseBD(row, idx, "B365<2.5");

        if (home == null && draw == null && away == null && over25 == null && under25 == null) {
            return;
        }

        Odds odds = oddsRepo.findByMatchIdAndBookmakerAndIsClosing(match.getId(), "B365", isClosing)
                .orElseGet(() -> Odds.builder()
                        .match(match)
                        .bookmaker("B365")
                        .isClosing(isClosing)
                        .build());
        odds.setHomeOdds(home);
        odds.setDrawOdds(draw);
        odds.setAwayOdds(away);
        odds.setOver25Odds(over25);
        odds.setUnder25Odds(under25);
        odds.setIsClosing(isClosing);
        oddsRepo.save(odds);
    }

    private Competition ensureCompetition(String leagueCode) {
        return competitionRepo.findByCode(leagueCode).orElseGet(() -> {
            String[] details = LEAGUE_MAP.getOrDefault(leagueCode, new String[]{leagueCode, "Unknown", leagueCode});
            return competitionRepo.save(Competition.builder()
                    .name(details[0]).country(details[1]).code(details[2]).build());
        });
    }

    private Team ensureTeam(String name, Competition competition) {
        return teamRepo.findByNameAndCompetitionId(name, competition.getId()).orElseGet(() ->
                teamRepo.save(Team.builder().name(name).competition(competition).build()));
    }

    private Map<String, Integer> buildIndex(String[] headers) {
        Map<String, Integer> map = new java.util.HashMap<>();
        for (int i = 0; i < headers.length; i++) {
            map.put(headers[i].trim(), i);
        }
        return map;
    }

    private String get(String[] row, Map<String, Integer> idx, String col) {
        Integer i = idx.get(col);
        if (i == null || i >= row.length) return null;
        String v = row[i].trim();
        return v.isEmpty() ? null : v;
    }

    private Integer parseInt(String[] row, Map<String, Integer> idx, String col) {
        String v = get(row, idx, col);
        if (v == null) return null;
        try { return Integer.parseInt(v); } catch (NumberFormatException e) { return null; }
    }

    private BigDecimal parseBD(String[] row, Map<String, Integer> idx, String col) {
        String v = get(row, idx, col);
        if (v == null) return null;
        try { return new BigDecimal(v); } catch (NumberFormatException e) { return null; }
    }

    private LocalDateTime parseDate(String dateStr) {
        // Try dd/MM/yy first, then dd/MM/yyyy, then yyyy-MM-dd
        for (String pattern : new String[]{"dd/MM/yy", "d/M/yy", "dd/MM/yyyy", "d/M/yyyy", "yyyy-MM-dd"}) {
            try {
                return LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(pattern)).atStartOfDay();
            } catch (Exception ignored) {}
        }
        throw new IllegalArgumentException("Cannot parse date: " + dateStr);
    }

    private String detectLeagueCode(String filename) {
        for (String code : LEAGUE_CODES) {
            if (filename.contains(code)) return code;
        }
        return null;
    }

    private String detectSeason(String filename) {
        // Matches patterns like "2324" -> "2023/2024" or "2425" -> "2024/2025"
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{2})(\\d{2})").matcher(filename);
        if (m.find()) {
            return "20" + m.group(1) + "/20" + m.group(2);
        }
        return null;
    }

    private String deriveSeason(LocalDate matchDate) {
        int startYear = matchDate.getMonthValue() >= 7 ? matchDate.getYear() : matchDate.getYear() - 1;
        return startYear + "/" + (startYear + 1);
    }

    private String normalizeTeamName(String name) {
        // Normalize common name variations across seasons
        Map<String, String> normMap = Map.ofEntries(
                Map.entry("Man United", "Manchester United"),
                Map.entry("Man City", "Manchester City"),
                Map.entry("Spurs", "Tottenham"),
                Map.entry("Leeds", "Leeds United"),
                Map.entry("Wolves", "Wolverhampton")
        );
        return normMap.getOrDefault(name, name);
    }
}
