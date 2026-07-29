from typing import Any

from .database import get_connection

ALLOWED_CONSENT_TYPES = {"privacy_notice", "explicit_consent", "terms"}


def _resolve_user(user: dict | None) -> dict:
    if user is None:
        raise ValueError("Authenticated user is required.")

    return user


def list_consents(user: dict | None = None) -> list[dict[str, Any]]:
    user = _resolve_user(user)

    with get_connection() as connection:
        with connection.cursor() as cursor:
            cursor.execute(
                """
                SELECT id, consent_type, consent_version, accepted, created_at
                FROM consent_logs
                WHERE user_id = %s
                ORDER BY created_at DESC
                """,
                (user["id"],),
            )
            records = cursor.fetchall()

    return [_serialize_consent(record) for record in records]


def add_consent(
    consent_type: str,
    consent_version: str,
    accepted: bool,
    user: dict | None = None,
) -> dict[str, Any]:
    if consent_type not in ALLOWED_CONSENT_TYPES:
        raise ValueError("Unsupported consent type.")

    user = _resolve_user(user)

    with get_connection() as connection:
        with connection.cursor() as cursor:
            cursor.execute(
                """
                INSERT INTO consent_logs (
                    user_id,
                    consent_type,
                    consent_version,
                    accepted
                )
                VALUES (%s, %s, %s, %s)
                RETURNING id, consent_type, consent_version, accepted, created_at
                """,
                (user["id"], consent_type, consent_version, accepted),
            )
            record = cursor.fetchone()

        connection.commit()

    return _serialize_consent(record)


def _serialize_consent(record: dict[str, Any]) -> dict[str, Any]:
    return {
        "id": str(record["id"]),
        "consent_type": record["consent_type"],
        "consent_version": record["consent_version"],
        "accepted": record["accepted"],
        "created_at": record["created_at"].isoformat(),
    }
