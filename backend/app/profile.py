from typing import Any

import logging

from .auth import delete_firebase_user
from .database import get_connection

logger = logging.getLogger(__name__)

DEFAULT_PROFILE = {
    "display_name": None,
    "role": "user",
    "institution": None,
    "title": None,
    "privacy_mode": "data_minimization",
    "updated_at": None,
}


def _resolve_user(user: dict | None) -> dict:
    if user is None:
        raise ValueError("Authenticated user is required.")

    return user


def get_profile(user: dict | None = None) -> dict[str, Any]:
    return _get_database_profile(user)


def update_profile(update: dict[str, Any], user: dict | None = None) -> dict[str, Any]:
    return _update_database_profile(update, user)


def delete_account(user: dict | None = None) -> dict[str, Any]:
    user = _resolve_user(user)

    with get_connection() as connection:
        with connection.cursor() as cursor:
            cursor.execute(
                """
                DELETE FROM users
                WHERE id = %s
                RETURNING id
                """,
                (user["id"],),
            )
            deleted_user = cursor.fetchone()

        connection.commit()

    firebase_user_deleted = False

    try:
        firebase_user_deleted = delete_firebase_user(user["firebase_uid"])
    except Exception as exc:
        logger.warning(
            "Firebase account deletion failed after database account deletion. firebase_uid=%s error_type=%s detail=%s",
            user["firebase_uid"],
            type(exc).__name__,
            str(exc),
        )

    return {
        "deleted": deleted_user is not None,
        "firebase_user_deleted": firebase_user_deleted,
        "detail": (
            "Account data was deleted. Firebase user was deleted."
            if firebase_user_deleted
            else "Account data was deleted. Firebase user deletion was skipped or could not be completed."
        ),
    }


def _get_database_profile(user: dict | None = None) -> dict[str, Any]:
    user = _resolve_user(user)

    with get_connection() as connection:
        with connection.cursor() as cursor:
            cursor.execute(
                """
                INSERT INTO profiles (user_id, display_name, institution, title)
                VALUES (%s, %s, %s, %s)
                ON CONFLICT (user_id) DO NOTHING
                """,
                (
                    user["id"],
                    DEFAULT_PROFILE["display_name"],
                    DEFAULT_PROFILE["institution"],
                    DEFAULT_PROFILE["title"],
                ),
            )
            cursor.execute(
                """
                SELECT
                    profiles.display_name,
                    users.role,
                    profiles.institution,
                    profiles.title,
                    profiles.updated_at
                FROM profiles
                JOIN users ON users.id = profiles.user_id
                WHERE profiles.user_id = %s
                """,
                (user["id"],),
            )
            profile = cursor.fetchone()

        connection.commit()

    return _serialize_database_profile(profile)


def _update_database_profile(update: dict[str, Any], user: dict | None = None) -> dict[str, Any]:
    user = _resolve_user(user)

    display_name = update.get("display_name")
    institution = update.get("institution")
    title = update.get("title")

    with get_connection() as connection:
        with connection.cursor() as cursor:
            cursor.execute(
                """
                INSERT INTO profiles (user_id, display_name, institution, title)
                VALUES (%s, %s, %s, %s)
                ON CONFLICT (user_id) DO NOTHING
                """,
                (
                    user["id"],
                    DEFAULT_PROFILE["display_name"],
                    DEFAULT_PROFILE["institution"],
                    DEFAULT_PROFILE["title"],
                ),
            )

            cursor.execute(
                """
                UPDATE profiles
                SET
                    display_name = COALESCE(%s, display_name),
                    institution = COALESCE(%s, institution),
                    title = COALESCE(%s, title)
                WHERE user_id = %s
                """,
                (
                    display_name.strip() if isinstance(display_name, str) and display_name.strip() else None,
                    institution.strip() if isinstance(institution, str) and institution.strip() else None,
                    title.strip() if isinstance(title, str) and title.strip() else None,
                    user["id"],
                ),
            )
            cursor.execute(
                """
                SELECT
                    profiles.display_name,
                    users.role,
                    profiles.institution,
                    profiles.title,
                    profiles.updated_at
                FROM profiles
                JOIN users ON users.id = profiles.user_id
                WHERE profiles.user_id = %s
                """,
                (user["id"],),
            )
            profile = cursor.fetchone()

        connection.commit()

    return _serialize_database_profile(profile)


def _serialize_database_profile(profile: dict[str, Any]) -> dict[str, Any]:
    return {
        "display_name": profile["display_name"],
        "role": profile["role"],
        "institution": profile["institution"],
        "title": profile["title"],
        "privacy_mode": "data_minimization",
        "updated_at": profile["updated_at"].isoformat(),
    }
