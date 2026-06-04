# Soccer AI Betting Platform — Full Build Plan

## TL;DR
Build a full-stack AI-powered soccer betting analytics platform from scratch. The workspace has all five directories (backend/, frontend/, database/, ml/, docs/) in place but completely empty. All architectural decisions are captured in the skills/ folder. Implementation flows: infrastructure → DB schema → data ingestion → feature engineering → ML service → backend API → frontend → tests/deploy.

---

## Phase 1 — Infrastructure & Foundation

1. `docker-compose.yml` at root — 4 services: `postgres` (:5432), `backend` Spring Boot (:8080), `frontend` React (:3000), `ml-service` Python FastAPI (:8000)
2. Spring Boot project scaffold in `backend/` — Maven, Java 21, dependencies: Spring Web, Spring Data JPA, Spring Scheduler, Flyway, PostgreSQL driver, Lombok, Spring Actuator
3. Python ML service scaffold in `ml/` — FastAPI, XGBoost, scikit-learn, pandas, joblib, uvicorn; `requirements.txt` + `main.py` entrypoint
4. React project scaffold in `frontend/` — Vite + TypeScript + Material UI + React Router + Axios + Recharts
5. `.env.example` at root for API keys (Football-Data, API-Football); `.gitignore` covers `.env`

*Steps 2–4 can run in parallel.*

---

## Phase 2 — Database Schema & Migrations

6. Flyway migrations in `database/migrations/` — 11 files:
   - `V1__create_competitions.sql`
   - `V2__create_teams.sql`
   - `V3__create_matches.sql` — includes halftime columns (hthg, htag, htr) and shot columns (hs, as_, hst, ast, hf, af, hc, ac, hy, ay, hr, ar)
   - `V4__create_odds.sql`
   - `V5__create_predictions.sql`
   - `V6__create_bets.sql`
   - `V7__create_team_match_features.sql`
   - `V8__create_head_to_head_features.sql`
   - `V9__create_market_predictions.sql`
   - `V10__create_players.sql`
   - `V11__create_player_match_stats.sql`
7. Wire Flyway in Spring Boot `application.yml` — runs migrations on startup

---

## Phase 3 — Data Ingestion Service

8. **HistoricalDataImporter** (`backend/src/.../ingestion/HistoricalDataImporter.java`):
   - Reads Football-Data.co.uk CSVs from a configurable path
   - Normalizes team names across seasons
   - Parses dates to ISO format
   - Upserts: competitions → teams → matches → odds → derived markets (BTTS, over/under, first half scores)
   - Triggered via Spring Boot `CommandLineRunner` or Admin REST endpoint
9. **ScheduledDataSync** (`ScheduledDataSync.java`) — Spring `@Scheduled`:
   - Every 12h: fetch upcoming fixtures + odds from API-Football → upsert matches + odds
   - Every 24h: fetch completed match results → update scores + derived markets
   - Exponential backoff retry on API failures
   - Deduplication by `(competition_id, home_team_id, away_team_id, match_date)`
10. **ApiFootballClient** — WebClient wrapper for `/fixtures`, `/odds`, `/standings`, `/players/squads`, `/injuries`

---

## Phase 4 — Feature Engineering

11. **TeamFormFeatureService** — rolling last-10-game window → all 21 `team_match_features` columns:
    - wins/draws/losses, avg goals scored/conceded, clean sheets, failed to score
    - over rates (1.5/2.5/3.5/4.5), BTTS rate, scored first rate, conceded first rate
    - first/second half goal rates, win by 2+ rate, lose by 2+ rate
12. **H2HFeatureService** — last-10 H2H matches → all 14 `head_to_head_features` columns:
    - h2h wins/draws, total goals, avg goals, over rates, BTTS rate, scored first rates, win by 2+ rates
13. **OddsFeatureService** — odds movement (opening vs closing), implied probability, market confidence
14. **FeatureOrchestrator** — triggers after each result update and before each prediction run; populates both feature tables
15. **PlayerFeatureService** — per-player: goals_last_5/10, shots, shots on target, xG, starts, penalty taker status, anytime/first goal rates; marks confidence LOW when confirmed lineup is missing

---

## Phase 5 — ML Service (Python FastAPI)

16. **train.py** — loads features from PostgreSQL via SQLAlchemy, trains 6 separate XGBoost classifiers:
    1. `match_result` — HOME_WIN / DRAW / AWAY_WIN
    2. `over_under_2_5` — OVER / UNDER
    3. `btts` — YES / NO
    4. `first_team_to_score` — HOME / AWAY / NO_GOAL
    5. `win_margin` — HOME_BY_1 / HOME_BY_2_PLUS / DRAW / AWAY_BY_1 / AWAY_BY_2_PLUS
    6. `half_goal_market` — HOME_SCORES_FIRST_HALF / HOME_SCORES_SECOND_HALF / AWAY_SCORES_FIRST_HALF / AWAY_SCORES_SECOND_HALF
    - 70/15/15 train/val/test split, stratified; metrics: accuracy, log loss, Brier score, ROI
    - Saves models with joblib to `ml/models/`
17. **FastAPI prediction endpoint** (`ml/main.py`):
    - `POST /predict` — accepts feature vector JSON, returns probabilities for all 6 models
    - `GET /health`
    - Models loaded from `ml/models/` at startup
18. **Value Bet Calculator** (Spring Boot service):
    - `EV = (model_prob × profit) - ((1 - model_prob) × stake)`
    - Filter: edge ≥ 5%, confidence ≥ 55%
    - Writes results to `market_predictions` table

*Step 16 and Step 17 can be built in parallel.*

---

## Phase 6 — Spring Boot REST API

19. **REST Controllers** per api-design.md spec:
    - `GET /api/matches/upcoming` — next 7 days with odds + prediction summary
    - `GET /api/matches/{id}` — full match detail + feature snapshot
    - `GET /api/predictions/{matchId}` — all 6 model outputs + value bets for match
    - `GET /api/value-bets` — active value bets filtered by edge ≥ 5%
    - `POST /api/bets` — record a bet (market, stake, odds, match_id)
    - `GET /api/bets/history` — paginated bet history with ROI, win rate, drawdown
    - `GET /api/dashboard` — aggregated stats: bankroll, ROI, active value bets count, recent results
    - `GET /api/admin/trigger-ingestion` — manually trigger historical CSV import
    - `GET /api/admin/trigger-prediction` — manually trigger feature + prediction run
20. **PredictionOrchestrationService** — calls ML service via HTTP, writes `market_predictions`, calculates EV, sets confidence level
21. **BankrollService** — balance tracking, enforces max 2% stake rule, calculates running drawdown

---

## Phase 7 — React Frontend (8 pages)

22. **App shell** — React Router v6 layout with MUI sidebar/nav linking all 8 pages
23. **Dashboard** — summary cards (bankroll, ROI, win rate, open bets), 7-day results chart (Recharts)
24. **Upcoming Matches** — fixture table with odds + prediction confidence badge, filterable by league; links to Prediction Detail
25. **Prediction Detail** — team form bar charts, H2H history table, 6-model probability gauges, value bet highlights for that match
26. **Value Bets** — positive EV bet list, sortable by edge %, market type, confidence; "Place Bet" action
27. **Bet History** — paginated table with WIN/LOSS/PENDING result badges, per-bet ROI and cumulative ROI chart
28. **Bankroll Manager** — current balance, deposit/withdraw actions, drawdown chart, stake calculator (enforces 2% max)
29. **Statistics** — historical model performance: accuracy by market, ROI over time, log loss trend
30. **Admin** — trigger data ingestion, trigger prediction run, view scheduler status, API key configuration

*Steps 23–30 can be built in parallel after the app shell (Step 22) is ready.*

---

## Phase 8 — Testing & Deployment

31. **Backend JUnit 5 tests** (≥ 80% coverage):
    - `FeatureServiceTest` — validate rolling window calculations for all 21 team form features
    - `EVCalculatorTest` — verify EV formula, edge filter, and confidence threshold
    - `ROICalculatorTest` — verify ROI and drawdown maths
    - `IngestionServiceTest` — deduplication, CSV parsing, retry logic
    - `MatchControllerTest` — Spring MVC test for each REST endpoint
32. **Frontend Jest tests** (React Testing Library):
    - Component tests for Dashboard, Value Bets, Bet History
    - Axios mock for all API calls
33. **GitHub Actions CI** (`.github/workflows/ci.yml`):
    - On push: run backend tests, run frontend tests, build Docker images
    - On merge to main: push images to Azure Container Registry
34. **Azure deployment**:
    - Azure Container Apps — backend, ml-service, frontend
    - Azure Database for PostgreSQL Flexible Server
    - Azure Key Vault for all secrets (API keys, DB credentials)
    - Azure Managed Grafana + Prometheus for monitoring

---

## Files to Create

```
docker-compose.yml
.env.example
.gitignore
.github/workflows/ci.yml

backend/pom.xml
backend/src/main/resources/application.yml
backend/src/main/java/...  (full Spring Boot source tree)

ml/requirements.txt
ml/main.py
ml/train.py
ml/models/  (populated after training)

frontend/package.json
frontend/vite.config.ts
frontend/src/  (full React source tree)

database/migrations/V1__create_competitions.sql
database/migrations/V2__create_teams.sql
database/migrations/V3__create_matches.sql
database/migrations/V4__create_odds.sql
database/migrations/V5__create_predictions.sql
database/migrations/V6__create_bets.sql
database/migrations/V7__create_team_match_features.sql
database/migrations/V8__create_head_to_head_features.sql
database/migrations/V9__create_market_predictions.sql
database/migrations/V10__create_players.sql
database/migrations/V11__create_player_match_stats.sql
```

---

## Verification Checklist

- [ ] `docker-compose up` starts all 4 services with no errors
- [ ] Flyway runs on backend startup — all 11 tables created
- [ ] Historical CSV import populates matches + odds for ≥ 5 leagues × 5 seasons
- [ ] Feature engineering populates `team_match_features` and `head_to_head_features` for all imported matches
- [ ] All 6 XGBoost models train successfully and save to `ml/models/`
- [ ] `POST /predict` returns valid probability JSON for a sample feature vector
- [ ] `GET /api/value-bets` returns bets with edge ≥ 5%
- [ ] Backend JUnit coverage ≥ 80% on all service classes
- [ ] React app renders all 8 pages without errors
- [ ] GitHub Actions CI pipeline passes on a test push

---

## Decisions & Scope Boundaries

- **Player props**: only predicted when confirmed lineup data is available; confidence marked LOW otherwise
- **No parlays/accumulators**: rejected per betting-strategy spec
- **Historical data source**: Football-Data.co.uk CSVs (free, 31 seasons); API-Football for live/upcoming data
- **Leagues to start**: Premier League, Championship, La Liga, Bundesliga, Serie A, Ligue 1, Eredivisie, Primeira Liga
- **Seasons to import**: 2015/2016 through 2025/2026 (last 11 seasons where available)
- **ML retraining**: manual trigger via admin endpoint in V1; automated scheduled retraining is a future enhancement
- **Secrets**: `.env` file locally, Azure Key Vault in production — never committed to the repository
