# Soccer AI Betting Platform

AI-assisted soccer analytics platform for importing historical match data, generating team and head-to-head features, training prediction models, finding value bets, and tracking bankroll performance.

## Stack

- Backend: Spring Boot 3, Java 21, PostgreSQL, Flyway
- Frontend: React, Vite, Material UI
- ML service: FastAPI, XGBoost, scikit-learn
- Local runtime: Docker Compose

## Historical Data

Historical CSVs are expected under `data/csv`. The importer is built around Football-Data style files and the local `notes.txt` column guide:

- Results: `Date`, `HomeTeam`, `AwayTeam`, `FTHG`, `FTAG`, `FTR`
- Half-time: `HTHG`, `HTAG`, `HTR`
- Match stats: `HS`, `AS`, `HST`, `AST`, `HF`, `AF`, `HC`, `AC`, `HY`, `AY`, `HR`, `AR`
- Odds: `B365H`, `B365D`, `B365A`, `B365>2.5`, `B365<2.5`, or closing variants with `C`

Supported starter league codes are `E0`, `E1`, `SP1`, `D1`, `I1`, `F1`, `N1`, and `P1`.

## Local Setup

1. Copy the example environment file:

   ```powershell
   Copy-Item .env.example .env
   ```

2. Install frontend dependencies:

   ```powershell
   cd frontend
   npm install
   ```

3. Use Java 21 for Maven. Confirm Maven is using the same Java version:

   ```powershell
   mvn -version
   ```

4. Start the app stack:

   ```powershell
   docker compose up --build
   ```

5. Open the frontend at:

   ```text
   http://localhost:3000
   ```

## Data Pipeline

After PostgreSQL and the backend are running:

1. Import historical CSVs:

   ```powershell
   Invoke-RestMethod -Method Post http://localhost:8080/api/admin/import-historical
   ```

2. Generate features for imported finished matches:

   ```powershell
   Invoke-RestMethod -Method Post http://localhost:8080/api/admin/generate-historical-features
   ```

3. Train ML models:

   ```powershell
   docker compose run --rm ml-service python train.py
   ```

   To train from the host instead, use Python 3.11 or 3.12, install `ml/requirements.txt`, and set `DATABASE_URL` if your local database credentials differ from `.env.example`.

4. Confirm the ML service has loaded models:

   ```powershell
   Invoke-RestMethod http://localhost:8000/health
   ```

## Verification Commands

Backend:

```powershell
cd backend
mvn test
```

Frontend:

```powershell
cd frontend
npm run build
```

ML syntax check:

```powershell
cd ml
python -m py_compile main.py train.py
```

## Notes

- Keep real API keys only in `.env`; never in `.env.example`.
- Generated model files under `ml/models` and local CSVs under `data/csv` are intentionally ignored.
- Historical imports are designed to be rerunnable: matches and B365 odds are updated when the same CSV rows are imported again.
