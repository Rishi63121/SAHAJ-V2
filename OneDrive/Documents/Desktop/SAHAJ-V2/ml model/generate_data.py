"""
SAHAJ — Data Generation Script
Person 2: Synthetic dataset generation for crowd score prediction.

Features:
    simulated_count  : int   (0–2000, people at the junction zone)
    hour_of_day      : int   (0–23)
    is_weekend       : int   (0 or 1)
    is_festival      : int   (0 or 1)
    event_type_enc   : int   (0=NONE, 1=TEMPLE_POOJA, 2=MARKET, 3=PROCESSION)
    zone_type_enc    : int   (0=NORMAL, 1=TEMPLE_APPROACH, 2=TEMPLE_ZONE)

Target:
    crowd_score : float (0.0–100.0)

Output:
    training_data.csv
"""

import numpy as np
import pandas as pd

# ── Reproducibility ───────────────────────────────────────────────────────────
np.random.seed(42)
N = 5000  # number of rows to generate

# ── Random feature generation ─────────────────────────────────────────────────
simulated_count = np.random.randint(0, 2001, size=N)          # 0–2000 people
hour_of_day     = np.random.randint(0, 24,   size=N)          # 0–23
is_weekend      = np.random.randint(0, 2,    size=N)          # 0 or 1
is_festival     = np.random.randint(0, 2,    size=N)          # 0 or 1
event_type_enc  = np.random.randint(0, 4,    size=N)          # 0=NONE, 1=TEMPLE_POOJA, 2=MARKET, 3=PROCESSION
zone_type_enc   = np.random.randint(0, 3,    size=N)          # 0=NORMAL, 1=TEMPLE_APPROACH, 2=TEMPLE_ZONE

# ── Crowd score computation (rule-based, as per context Section 8) ─────────────
base = simulated_count / 20.0                                  # caps at 100 when count=2000

# Apply multipliers
base = np.where(is_weekend == 1,            base * 1.2, base)
base = np.where(is_festival == 1,           base * 1.5, base)
base = np.where(event_type_enc == 1,        base * 1.3, base)  # TEMPLE_POOJA
base = np.where(zone_type_enc == 2,         base * 1.1, base)  # TEMPLE_ZONE

# Add Gaussian noise to simulate real-world variability
noise = np.random.normal(loc=0, scale=3, size=N)
base = base + noise

# Clip to valid range [0, 100]
crowd_score = np.clip(base, 0.0, 100.0).round(2)

# ── Assemble DataFrame ────────────────────────────────────────────────────────
df = pd.DataFrame({
    'simulated_count': simulated_count,
    'hour_of_day':     hour_of_day,
    'is_weekend':      is_weekend,
    'is_festival':     is_festival,
    'event_type_enc':  event_type_enc,
    'zone_type_enc':   zone_type_enc,
    'crowd_score':     crowd_score
})

# ── Save ──────────────────────────────────────────────────────────────────────
df.to_csv('training_data.csv', index=False)

print(f"✅ Dataset generated: {N} rows → training_data.csv")
print(f"\nSample rows:")
print(df.head(10).to_string(index=False))
print(f"\nStats:")
print(df['crowd_score'].describe().round(2))
print(f"\nScore distribution:")
print(f"  CLEAR    (0–25):   {((df.crowd_score >= 0)  & (df.crowd_score <= 25)).sum()} rows")
print(f"  MODERATE (26–50):  {((df.crowd_score > 25)  & (df.crowd_score <= 50)).sum()} rows")
print(f"  HIGH     (51–75):  {((df.crowd_score > 50)  & (df.crowd_score <= 75)).sum()} rows")
print(f"  CRITICAL (76–100): {((df.crowd_score > 75)  & (df.crowd_score <= 100)).sum()} rows")