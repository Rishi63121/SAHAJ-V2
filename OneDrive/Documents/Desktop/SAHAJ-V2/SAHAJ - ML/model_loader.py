import pickle
import os
import numpy as np
from sklearn.ensemble import GradientBoostingRegressor

MODEL_PATH = os.path.join(os.path.dirname(__file__), "trained_model.pkl")


def _load_or_generate_model():
    """
    Load the trained model from disk.
    If trained_model.pkl is not yet available (waiting for Person 2),
    this generates a temporary fallback model trained on the same
    synthetic rules so the service is runnable immediately.
    """
    if os.path.exists(MODEL_PATH):
        print(f"[model_loader] Loading model from {MODEL_PATH}")
        with open(MODEL_PATH, "rb") as f:
            return pickle.load(f)

    # --- Fallback: generate + train on the fly (same logic as Person 2) ---
    print("[model_loader] trained_model.pkl not found. Generating fallback model...")
    import pandas as pd

    np.random.seed(42)
    n = 5000
    simulated_count = np.random.randint(0, 2001, n)
    hour_of_day     = np.random.randint(0, 24, n)
    is_weekend      = np.random.randint(0, 2, n)
    is_festival     = np.random.randint(0, 2, n)
    event_type_enc  = np.random.randint(0, 4, n)
    zone_type_enc   = np.random.randint(0, 3, n)

    base = simulated_count / 20.0
    base = np.where(is_weekend  == 1, base * 1.2, base)
    base = np.where(is_festival == 1, base * 1.5, base)
    base = np.where(event_type_enc == 1, base * 1.3, base)  # TEMPLE_POOJA
    base = np.where(zone_type_enc  == 2, base * 1.1, base)  # TEMPLE_ZONE
    base += np.random.normal(0, 3, n)
    crowd_score = np.clip(base, 0, 100)

    X = np.stack([simulated_count, hour_of_day, is_weekend,
                  is_festival, event_type_enc, zone_type_enc], axis=1)
    y = crowd_score

    fallback_model = GradientBoostingRegressor(n_estimators=100, max_depth=4, random_state=42)
    fallback_model.fit(X, y)

    # Save so subsequent restarts are faster
    with open(MODEL_PATH, "wb") as f:
        pickle.dump(fallback_model, f)
    print("[model_loader] Fallback model trained and saved to trained_model.pkl")
    return fallback_model


model = _load_or_generate_model()
print("[model_loader] Model ready. Sample prediction (850 people, 11am, weekend, TEMPLE_POOJA, TEMPLE_ZONE):",
      round(float(np.clip(model.predict([[850, 11, 1, 0, 1, 2]])[0], 0, 100)), 1))