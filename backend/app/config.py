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

UPLOAD_DIR = BASE_DIR / "uploads"
CERT_DIR = BASE_DIR / "certs"
TLS_CERT_PATH = CERT_DIR / "cert.pem"
TLS_KEY_PATH = CERT_DIR / "key.pem"

STORE_UPLOADED_IMAGES = False
MAX_UPLOAD_SIZE_BYTES = 10 * 1024 * 1024
MODEL_PRELOAD_ON_STARTUP = os.getenv("MODEL_PRELOAD_ON_STARTUP", "false").lower() in {
    "1",
    "true",
    "yes",
}
TORCH_NUM_THREADS = int(os.getenv("TORCH_NUM_THREADS", "1"))

DATABASE_URL = os.getenv("DATABASE_URL", "").strip()
DATABASE_CONNECT_TIMEOUT = int(os.getenv("DATABASE_CONNECT_TIMEOUT", "5"))

DEMO_FIREBASE_UID = os.getenv("DEMO_FIREBASE_UID", "demo-firebase-user")
DEMO_USER_EMAIL = os.getenv("DEMO_USER_EMAIL", "demo@example.com")
DEMO_USER_ROLE = os.getenv("DEMO_USER_ROLE", "doctor")

FIREBASE_PROJECT_ID = os.getenv("FIREBASE_PROJECT_ID", "").strip()
FIREBASE_CREDENTIALS_PATH = os.getenv("FIREBASE_CREDENTIALS_PATH", "").strip()
FIREBASE_CREDENTIALS_JSON = os.getenv("FIREBASE_CREDENTIALS_JSON", "").strip()
FIREBASE_WEB_API_KEY = os.getenv("FIREBASE_WEB_API_KEY", "").strip()
FIREBASE_AUTH_REQUIRED = os.getenv("FIREBASE_AUTH_REQUIRED", "true").lower() in {
    "1",
    "true",
    "yes",
}

CORS_ALLOWED_ORIGINS = [
    "https://localhost:3000",
    "https://127.0.0.1:3000",
    "https://localhost:5173",
    "https://127.0.0.1:5173",
    "https://localhost:8443",
    "https://127.0.0.1:8443",
]

CLASS_NAMES = [
    "normal",
    "pneumonia",
    "tuberculosis"
]
