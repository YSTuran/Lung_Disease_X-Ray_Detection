from fastapi import APIRouter

from ..database import ping_database
from ..model import load_model
from ..schemas import HealthResponse, MessageResponse

router = APIRouter(tags=["System"])


@router.get(
    "/",
    response_model=MessageResponse,
    summary="API calisma durumunu dondurur.",
)
def root():
    return {"message": "Lung Disease X-Ray Detection API is running"}


@router.get(
    "/health",
    response_model=HealthResponse,
    summary="Model ve veritabani saglik durumunu kontrol eder.",
)
def health():
    load_model()

    return {
        "status": "ok",
        "model_loaded": True,
        "database": ping_database(),
    }
