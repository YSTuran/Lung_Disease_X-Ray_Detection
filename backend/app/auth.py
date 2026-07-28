from pathlib import Path
import json
import logging

import firebase_admin
from fastapi import Depends, HTTPException, status
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from firebase_admin import auth as firebase_auth
from firebase_admin import credentials

from .config import (
    BASE_DIR,
    FIREBASE_AUTH_REQUIRED,
    FIREBASE_CREDENTIALS_JSON,
    FIREBASE_CREDENTIALS_PATH,
    FIREBASE_PROJECT_ID,
)
from .database import (
    get_or_create_demo_user,
    get_or_create_user,
    is_database_configured,
)

logger = logging.getLogger(__name__)

bearer_scheme = HTTPBearer(
    auto_error=False,
    scheme_name="FirebaseAuth",
    bearerFormat="JWT",
    description="Firebase Authentication ID token. Use: Bearer <firebase_id_token>",
)


def initialize_firebase_app():
    try:
        firebase_admin.get_app()
        return
    except ValueError:
        pass

    options = {}

    if FIREBASE_PROJECT_ID:
        options["projectId"] = FIREBASE_PROJECT_ID

    if FIREBASE_CREDENTIALS_PATH:
        credentials_paths = _get_firebase_credentials_path_candidates()

        for credentials_path in credentials_paths:
            if credentials_path.exists():
                firebase_admin.initialize_app(
                    credentials.Certificate(str(credentials_path)),
                    options,
                )
                return

        if FIREBASE_CREDENTIALS_JSON:
            firebase_admin.initialize_app(
                credentials.Certificate(json.loads(FIREBASE_CREDENTIALS_JSON)),
                options,
            )
            return

        searched_paths = ", ".join(str(path) for path in credentials_paths)
        raise RuntimeError(f"Firebase credentials file not found. searched_paths={searched_paths}")

    if FIREBASE_CREDENTIALS_JSON:
        firebase_admin.initialize_app(
            credentials.Certificate(json.loads(FIREBASE_CREDENTIALS_JSON)),
            options,
        )
        return

    firebase_admin.initialize_app(options=options or None)


def _get_firebase_credentials_path_candidates() -> list[Path]:
    configured_path = Path(FIREBASE_CREDENTIALS_PATH)
    candidates: list[Path] = []

    if configured_path.is_absolute():
        candidates.append(configured_path)
        candidates.append(BASE_DIR / configured_path.name)
        candidates.append(Path.cwd() / configured_path.name)
    else:
        candidates.append(BASE_DIR / configured_path)
        candidates.append(Path.cwd() / configured_path)
        candidates.append(Path("/etc/secrets") / configured_path.name)

    return list(dict.fromkeys(candidates))


def get_current_user(
    token: HTTPAuthorizationCredentials | None = Depends(bearer_scheme),
) -> dict:
    if not FIREBASE_AUTH_REQUIRED:
        if is_database_configured():
            return get_or_create_demo_user()

        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="DATABASE_URL must be configured before using protected endpoints.",
        )

    if token is None or token.scheme.lower() != "bearer":
        logger.warning("Firebase auth failed: missing bearer token.")
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Missing Firebase bearer token.",
            headers={"WWW-Authenticate": "Bearer"},
        )

    try:
        initialize_firebase_app()
        decoded_token = firebase_auth.verify_id_token(token.credentials)
    except Exception as exc:
        logger.warning(
            "Firebase auth failed: invalid token. error_type=%s detail=%s",
            type(exc).__name__,
            str(exc),
        )
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Invalid Firebase token.",
            headers={"WWW-Authenticate": "Bearer"},
        ) from exc

    firebase_uid = decoded_token.get("uid")

    if not firebase_uid:
        logger.warning("Firebase auth failed: decoded token has no uid.")
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Firebase token does not include a uid.",
            headers={"WWW-Authenticate": "Bearer"},
        )

    if not is_database_configured():
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="DATABASE_URL must be configured before using authenticated endpoints.",
        )

    return get_or_create_user(
        firebase_uid=firebase_uid,
        email=decoded_token.get("email"),
        role="user",
    )


def delete_firebase_user(firebase_uid: str) -> bool:
    if not FIREBASE_AUTH_REQUIRED:
        return False

    initialize_firebase_app()
    firebase_auth.delete_user(firebase_uid)
    return True
