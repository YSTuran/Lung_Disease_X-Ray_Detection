from pathlib import Path
import sys

BACKEND_DIR = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(BACKEND_DIR))

from app.auth import initialize_firebase_app
from app.config import (
    BASE_DIR,
    FIREBASE_AUTH_REQUIRED,
    FIREBASE_CREDENTIALS_PATH,
    FIREBASE_PROJECT_ID,
)
from app.database import ping_database


def main():
    env_path = BASE_DIR / ".env"
    print(f".env exists: {env_path.exists()}")

    database_status = ping_database()
    print(f"database configured: {database_status['configured']}")
    print(f"database connected: {database_status['connected']}")
    print(f"database detail: {database_status['detail']}")

    print(f"firebase auth required: {FIREBASE_AUTH_REQUIRED}")
    print(f"firebase project id set: {bool(FIREBASE_PROJECT_ID)}")

    if FIREBASE_CREDENTIALS_PATH:
        credentials_path = Path(FIREBASE_CREDENTIALS_PATH)

        if not credentials_path.is_absolute():
            credentials_path = BASE_DIR / credentials_path

        print(f"firebase credentials exists: {credentials_path.exists()}")
    else:
        print("firebase credentials exists: false")

    if FIREBASE_AUTH_REQUIRED and FIREBASE_PROJECT_ID:
        try:
            initialize_firebase_app()
            print("firebase admin initialized: true")
        except Exception as exc:
            print("firebase admin initialized: false")
            print(f"firebase detail: {exc}")


if __name__ == "__main__":
    main()
