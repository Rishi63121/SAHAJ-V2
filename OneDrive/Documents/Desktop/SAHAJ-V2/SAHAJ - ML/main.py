import random
import numpy as np
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware

from schemas import PredictRequest, PredictResponse
from model_loader import model

app = FastAPI(
    title="SAHAJ ML Service",
    description="Crowd score prediction service for SAHAJ Smart Traffic Management",
    version="1.0.0",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)


# ---------------------------------------------------------------------------
# Health check
# ---------------------------------------------------------------------------

@app.get("/health")
def health():
    return {"status": "ok"}


# ---------------------------------------------------------------------------
# Predict crowd score
# ---------------------------------------------------------------------------

@app.post("/predict", response_model=PredictResponse)
def predict(req: PredictRequest):
    """
    Accepts crowd input features and returns:
      - score     : float 0-100
      - severity  : CLEAR / MODERATE / HIGH / CRITICAL
      - confidence: float (fixed at 0.91 for this demo)

    Called ONCE by Spring Boot when a crowd event is triggered.
    """
    features = [[
        req.simulated_count,
        req.hour_of_day,
        int(req.is_weekend),
        int(req.is_festival),
        req.event_type_enc,
        req.zone_type_enc,
    ]]

    raw_score = float(model.predict(features)[0])
    score = round(float(np.clip(raw_score, 0, 100)), 1)

    if score >= 76:
        severity = "CRITICAL"
    elif score >= 51:
        severity = "HIGH"
    elif score >= 26:
        severity = "MODERATE"
    else:
        severity = "CLEAR"

    return PredictResponse(score=score, severity=severity, confidence=0.91)


# ---------------------------------------------------------------------------
# Mock mobile / WiFi probe density endpoint (architecture demo for judges)
# ---------------------------------------------------------------------------

@app.get("/density/mobile/{junction_id}")
def mock_mobile_density(junction_id: str):
    """
    In real deployment this would read from WiFi/Bluetooth probe-request
    sensors counting unique MAC addresses at each junction.
    For the hackathon this returns plausible mock data.
    """
    probe_count      = random.randint(20, 200)
    estimated_people = random.randint(50, 500)
    return {
        "junction_id":      junction_id,
        "probe_count":      probe_count,
        "estimated_people": estimated_people,
        "source":           "wifi_probe_mock",
    }


# ---------------------------------------------------------------------------
# Run with:
#   uvicorn main:app --host 0.0.0.0 --port 8000 --reload
# ---------------------------------------------------------------------------