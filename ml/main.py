"""
ML FastAPI Service — Soccer AI Betting Platform
POST /predict  — returns probabilities from all 6 trained models
GET  /health   — liveness check
"""
import os
from contextlib import asynccontextmanager
from typing import Dict, List, Optional

import joblib
import numpy as np
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel

MODELS_DIR = os.path.join(os.path.dirname(__file__), "models")

MODEL_NAMES = [
    "result_1x2",
    "over_25",
    "over_35",
    "btts",
    "home_cs",
    "away_cs",
]

_models: Dict[str, dict] = {}


def load_models():
    for name in MODEL_NAMES:
        path = os.path.join(MODELS_DIR, f"{name}.joblib")
        if os.path.exists(path):
            _models[name] = joblib.load(path)
        else:
            print(f"Warning: model file not found: {path}")


@asynccontextmanager
async def lifespan(app: FastAPI):
    load_models()
    yield


app = FastAPI(title="Soccer AI ML Service", lifespan=lifespan)


class PredictionRequest(BaseModel):
    match_id: Optional[int] = None
    features: Dict[str, float]


class ModelPrediction(BaseModel):
    probabilities: List[float]
    classes: List[int]
    confidence: float


class PredictionResponse(BaseModel):
    match_id: Optional[int]
    result_1x2: Optional[ModelPrediction] = None    # [H, D, A] probabilities
    over_25: Optional[ModelPrediction] = None
    over_35: Optional[ModelPrediction] = None
    btts: Optional[ModelPrediction] = None
    home_cs: Optional[ModelPrediction] = None
    away_cs: Optional[ModelPrediction] = None


def run_model(name: str, features: Dict[str, float]) -> Optional[ModelPrediction]:
    if name not in _models:
        return None
    artifact = _models[name]
    model = artifact["model"]
    feature_cols = artifact["feature_cols"]

    X = np.array([[features.get(c, 0.0) for c in feature_cols]])
    proba = model.predict_proba(X)[0].tolist()
    classes = model.classes_.tolist()
    confidence = float(max(proba))
    return ModelPrediction(probabilities=proba, classes=classes, confidence=confidence)


@app.post("/predict", response_model=PredictionResponse)
def predict(req: PredictionRequest):
    if not _models:
        raise HTTPException(status_code=503, detail="Models not loaded. Run train.py first.")

    return PredictionResponse(
        match_id=req.match_id,
        result_1x2=run_model("result_1x2", req.features),
        over_25=run_model("over_25", req.features),
        over_35=run_model("over_35", req.features),
        btts=run_model("btts", req.features),
        home_cs=run_model("home_cs", req.features),
        away_cs=run_model("away_cs", req.features),
    )


@app.get("/health")
def health():
    return {"status": "ok", "models_loaded": list(_models.keys())}
