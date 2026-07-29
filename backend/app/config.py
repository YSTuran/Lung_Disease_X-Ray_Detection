import os
from pathlib import Path

from dotenv import load_dotenv

BASE_DIR = Path(__file__).resolve().parent.parent
load_dotenv(BASE_DIR / ".env")

MODEL_DIR = BASE_DIR / "models"

MODEL_PATH = MODEL_DIR / "model.pt"

MODEL_NAME = "DenseNet121"
MODEL_VERSION = MODEL_PATH.stem
INPUT_SIZE = (320, 320)

MAX_UPLOAD_SIZE_BYTES = 10 * 1024 * 1024
TRUE_VALUES = {"1", "true", "yes"}


def _is_enabled(name: str, default: str = "false") -> bool:
    return os.getenv(name, default).strip().lower() in TRUE_VALUES


def _parse_csv_env(name: str) -> list[str]:
    return [
        value.strip()
        for value in os.getenv(name, "").split(",")
        if value.strip()
    ]


MODEL_PRELOAD_ON_STARTUP = _is_enabled("MODEL_PRELOAD_ON_STARTUP")
TORCH_NUM_THREADS = int(os.getenv("TORCH_NUM_THREADS", "1"))

DATABASE_URL = os.getenv("DATABASE_URL", "").strip()
DATABASE_CONNECT_TIMEOUT = int(os.getenv("DATABASE_CONNECT_TIMEOUT", "5"))

FIREBASE_PROJECT_ID = os.getenv("FIREBASE_PROJECT_ID", "").strip()
FIREBASE_CREDENTIALS_PATH = os.getenv("FIREBASE_CREDENTIALS_PATH", "").strip()
FIREBASE_CREDENTIALS_JSON = os.getenv("FIREBASE_CREDENTIALS_JSON", "").strip()
FIREBASE_WEB_API_KEY = os.getenv("FIREBASE_WEB_API_KEY", "").strip()
FIREBASE_AUTH_REQUIRED = _is_enabled("FIREBASE_AUTH_REQUIRED", "true")

CORS_ALLOWED_ORIGINS = _parse_csv_env("CORS_ALLOWED_ORIGINS")

CLASS_NAMES = [
    "normal",
    "pneumonia",
    "tuberculosis"
]
