import asyncio
import logging
from contextlib import asynccontextmanager

from fastapi import FastAPI
from fastapi.concurrency import run_in_threadpool
from fastapi.middleware.cors import CORSMiddleware

from .config import (
    CORS_ALLOWED_ORIGINS,
    MODEL_PRELOAD_ON_STARTUP,
    STORE_UPLOADED_IMAGES,
    UPLOAD_DIR,
)
from .routers import auth, consents, history, model_info, prediction, profile, system

logger = logging.getLogger(__name__)


def _load_model_for_warmup():
    from .model import load_model

    load_model()


async def _warm_up_model():
    try:
        await run_in_threadpool(_load_model_for_warmup)
        logger.info("Model warm-up completed.")
    except Exception:
        logger.exception("Model warm-up failed.")


@asynccontextmanager
async def lifespan(app: FastAPI):
    if STORE_UPLOADED_IMAGES:
        UPLOAD_DIR.mkdir(parents=True, exist_ok=True)

    warmup_task = None

    if MODEL_PRELOAD_ON_STARTUP:
        warmup_task = asyncio.create_task(_warm_up_model())

    yield

    if warmup_task is not None and not warmup_task.done():
        warmup_task.cancel()


app = FastAPI(
    title="Lung Disease X-Ray Detection API",
    description=(
        "Firebase Authentication ile korunan, PostgreSQL tabanli ve "
        "yuklenen rontgen goruntusunu kalici olarak saklamayan tahmin API'si."
    ),
    version="0.2.0",
    lifespan=lifespan,
    openapi_tags=[
        {
            "name": "System",
            "description": "API durumu, saglik kontrolu ve genel bilgiler.",
        },
        {
            "name": "Authentication",
            "description": "Firebase ID token ile kullanici dogrulama kontrolleri.",
        },
        {
            "name": "Prediction",
            "description": "Rontgen goruntusu analizi ve model tahmini.",
        },
        {
            "name": "History",
            "description": "Kullaniciya ait tahmin gecmisi islemleri.",
        },
        {
            "name": "Profile",
            "description": "Kullanici profil bilgileri.",
        },
        {
            "name": "Consent",
            "description": "KVKK aydinlatma ve acik riza kayitlari.",
        },
        {
            "name": "Model",
            "description": "Yuklu model hakkinda teknik bilgiler.",
        },
    ],
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=CORS_ALLOWED_ORIGINS,
    allow_credentials=True,
    allow_methods=["GET", "POST", "PUT", "DELETE"],
    allow_headers=["*"],
)

app.include_router(system.router)
app.include_router(auth.router)
app.include_router(prediction.router)
app.include_router(history.router)
app.include_router(profile.router)
app.include_router(model_info.router)
app.include_router(consents.router)
