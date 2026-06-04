# Historical Data Strategy

Goal:
Collect 5–10 years of soccer match history for model training, backtesting, and betting-market prediction.

## Primary Historical Source

Use Football-Data.co.uk as the first historical dataset.

Reason:
- Free CSV downloads
- 31 seasons of results
- 26 seasons of betting odds
- Match stats and odds markets
- Easy to import into PostgreSQL

Source:
https://www.football-data.co.uk/data.php

## Leagues to Start With

Start with major European leagues:

- English Premier League
- English Championship
- La Liga
- Bundesliga
- Serie A
- Ligue 1
- Eredivisie
- Portuguese Primeira Liga

## Seasons to Import

Minimum:
- Last 5 seasons

Preferred:
- Last 10 seasons

Example:
If current season is 2025/2026, import:

- 2015/2016
- 2016/2017
- 2017/2018
- 2018/2019
- 2019/2020
- 2020/2021
- 2021/2022
- 2022/2023
- 2023/2024
- 2024/2025
- 2025/2026

## Data Required From Historical CSV

Import these fields where available:

- Date
- HomeTeam
- AwayTeam
- FTHG
- FTAG
- FTR
- HTHG
- HTAG
- HTR
- HS
- AS
- HST
- AST
- HF
- AF
- HC
- AC
- HY
- AY
- HR
- AR
- B365H
- B365D
- B365A
- B365Over2.5
- B365Under2.5
- Pinnacle odds where available
- Max odds where available
- Average odds where available

## Secondary Sources

Use API-Football for:
- upcoming fixtures
- live fixtures
- lineups
- injuries
- player statistics
- odds
- team standings

Use StatsBomb Open Data for:
- event-level data
- shots
- passes
- xG-style research
- advanced model experimentation

Use Kaggle European Soccer Database only for older research/backtesting.
It includes 25,000+ matches and player/team attributes from 2008 to 2016, but it is outdated.

## Ingestion Process

1. Download CSV files by league and season.
2. Normalize team names.
3. Convert dates to standard ISO format.
4. Insert competitions.
5. Insert teams.
6. Insert matches.
7. Insert odds.
8. Generate derived markets.
9. Generate rolling last-10 team features.
10. Generate last-10 head-to-head features.

## Derived Market Labels

For each historical match, calculate:

- over_0_5
- over_1_5
- over_2_5
- over_3_5
- over_4_5
- under_1_5
- under_2_5
- under_3_5
- under_4_5
- both_teams_to_score
- home_scored_first, if event data is available
- away_scored_first, if event data is available
- home_win_by_2_plus
- away_win_by_2_plus
- home_scored_first_half
- away_scored_first_half
- home_scored_second_half
- away_scored_second_half

## Important Limitation

Football-Data.co.uk has strong match result and odds data, but it may not provide full event-level data such as exact first scorer or player scorer.

For player scorer markets, use API-Football or another provider with:
- lineups
- player goals
- shots
- minutes
- injuries
- substitutions