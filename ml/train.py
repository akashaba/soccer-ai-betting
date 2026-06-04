"""
ML Training Script — Soccer AI Betting Platform
Trains 6 XGBoost classifiers from PostgreSQL feature tables.
"""
import os
import joblib
import numpy as np
import pandas as pd
from sqlalchemy import create_engine
from xgboost import XGBClassifier
from sklearn.model_selection import train_test_split
from sklearn.metrics import accuracy_score, brier_score_loss
from sklearn.preprocessing import LabelEncoder

DB_URL = os.getenv("DATABASE_URL", "postgresql://soccer_user:soccer_pass@localhost:5432/soccer_ai")
MODELS_DIR = os.path.join(os.path.dirname(__file__), "models")

os.makedirs(MODELS_DIR, exist_ok=True)

engine = create_engine(DB_URL)

FEATURE_COLS = [
    # Home team
    "h_wins_last10", "h_draws_last10", "h_losses_last10",
    "h_avg_goals_scored", "h_avg_goals_conceded",
    "h_clean_sheets", "h_failed_to_score",
    "h_over25_rate", "h_btts_rate",
    "h_scored_first_rate", "h_win_by2plus_rate",
    # Away team
    "a_wins_last10", "a_draws_last10", "a_losses_last10",
    "a_avg_goals_scored", "a_avg_goals_conceded",
    "a_clean_sheets", "a_failed_to_score",
    "a_over25_rate", "a_btts_rate",
    "a_scored_first_rate", "a_win_by2plus_rate",
    # H2H
    "h2h_home_wins", "h2h_away_wins", "h2h_draws",
    "h2h_avg_goals", "h2h_over25_rate", "h2h_btts_rate",
]


def load_data():
    query = """
    SELECT
        m.id AS match_id,
        m.result,
        m.home_score,
        m.away_score,
        -- home team features
        htf.wins_last10            AS h_wins_last10,
        htf.draws_last10           AS h_draws_last10,
        htf.losses_last10          AS h_losses_last10,
        htf.avg_goals_scored       AS h_avg_goals_scored,
        htf.avg_goals_conceded     AS h_avg_goals_conceded,
        htf.clean_sheets           AS h_clean_sheets,
        htf.failed_to_score        AS h_failed_to_score,
        htf.over_2_5_rate          AS h_over25_rate,
        htf.btts_rate              AS h_btts_rate,
        htf.scored_first_rate      AS h_scored_first_rate,
        htf.win_by_2_plus_rate     AS h_win_by2plus_rate,
        -- away team features
        atf.wins_last10            AS a_wins_last10,
        atf.draws_last10           AS a_draws_last10,
        atf.losses_last10          AS a_losses_last10,
        atf.avg_goals_scored       AS a_avg_goals_scored,
        atf.avg_goals_conceded     AS a_avg_goals_conceded,
        atf.clean_sheets           AS a_clean_sheets,
        atf.failed_to_score        AS a_failed_to_score,
        atf.over_2_5_rate          AS a_over25_rate,
        atf.btts_rate              AS a_btts_rate,
        atf.scored_first_rate      AS a_scored_first_rate,
        atf.win_by_2_plus_rate     AS a_win_by2plus_rate,
        -- h2h features
        h2h.home_team_h2h_wins     AS h2h_home_wins,
        h2h.away_team_h2h_wins     AS h2h_away_wins,
        h2h.h2h_draws              AS h2h_draws,
        h2h.h2h_avg_goals          AS h2h_avg_goals,
        h2h.h2h_over_2_5_rate      AS h2h_over25_rate,
        h2h.h2h_btts_rate          AS h2h_btts_rate
    FROM matches m
    JOIN team_match_features htf ON htf.match_id = m.id AND htf.team_id = m.home_team_id
    JOIN team_match_features atf ON atf.match_id = m.id AND atf.team_id = m.away_team_id
    LEFT JOIN head_to_head_features h2h ON h2h.match_id = m.id
    WHERE m.status = 'FINISHED'
      AND m.result IS NOT NULL
      AND m.home_score IS NOT NULL
    """
    return pd.read_sql(query, engine)


def build_targets(df):
    targets = {}
    # 1x2 result
    targets["result_1x2"] = df["result"].map({"H": 0, "D": 1, "A": 2}).astype(int)
    # Over/Under 2.5
    total = df["home_score"] + df["away_score"]
    targets["over_25"] = (total > 2.5).astype(int)
    targets["over_35"] = (total > 3.5).astype(int)
    # BTTS
    targets["btts"] = ((df["home_score"] > 0) & (df["away_score"] > 0)).astype(int)
    # Home/Away clean sheet
    targets["home_cs"] = (df["away_score"] == 0).astype(int)
    targets["away_cs"] = (df["home_score"] == 0).astype(int)
    return targets


def train_and_save():
    print("Loading data from PostgreSQL...")
    df = load_data()
    print(f"  Loaded {len(df)} rows")

    if len(df) < 100:
        print("Not enough data to train (need >=100 rows). Run historical import, then generate historical features.")
        return

    X = df[FEATURE_COLS].fillna(0)
    targets = build_targets(df)

    metrics = {}
    for target_name, y in targets.items():
        n_classes = y.nunique()
        print(f"Training model: {target_name}  ({n_classes} classes, {len(y)} samples)")

        X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.15, random_state=42)

        params = {
            "n_estimators": 200,
            "max_depth": 4,
            "learning_rate": 0.05,
            "subsample": 0.8,
            "colsample_bytree": 0.8,
            "use_label_encoder": False,
            "eval_metric": "mlogloss" if n_classes > 2 else "logloss",
            "random_state": 42,
        }
        if n_classes > 2:
            params["objective"] = "multi:softprob"
            params["num_class"] = n_classes

        model = XGBClassifier(**params)
        model.fit(X_train, y_train, eval_set=[(X_test, y_test)], verbose=False)

        preds = model.predict(X_test)
        acc = accuracy_score(y_test, preds)
        metrics[target_name] = {"accuracy": acc}
        print(f"  Accuracy: {acc:.4f}")

        out_path = os.path.join(MODELS_DIR, f"{target_name}.joblib")
        joblib.dump({"model": model, "feature_cols": FEATURE_COLS}, out_path)
        print(f"  Saved -> {out_path}")

    print("\nTraining complete.")
    for k, v in metrics.items():
        print(f"  {k}: {v}")


if __name__ == "__main__":
    train_and_save()
