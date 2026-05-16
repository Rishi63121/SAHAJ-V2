from pydantic import BaseModel


class PredictRequest(BaseModel):
    junction_id: str
    simulated_count: int
    hour_of_day: int = 11
    is_weekend: bool = True
    is_festival: bool = False
    event_type_enc: int = 1   # 0=NONE, 1=TEMPLE_POOJA, 2=MARKET, 3=PROCESSION
    zone_type_enc: int = 2    # 0=NORMAL, 1=TEMPLE_APPROACH, 2=TEMPLE_ZONE


class PredictResponse(BaseModel):
    score: float
    severity: str
    confidence: float