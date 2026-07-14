from contextlib import contextmanager
from typing import Iterator

import psycopg
from psycopg.rows import dict_row

from .config import (
    DATABASE_CONNECT_TIMEOUT,
    DATABASE_URL,
    DEMO_FIREBASE_UID,
    DEMO_USER_EMAIL,
    DEMO_USER_ROLE,
)


class DatabaseNotConfiguredError(RuntimeError):
    pass


def is_database_configured() -> bool:
    return bool(DATABASE_URL)


@contextmanager
def get_connection() -> Iterator[psycopg.Connection]:
    if not DATABASE_URL:
        raise DatabaseNotConfiguredError("DATABASE_URL is not configured.")

    connection = psycopg.connect(
        DATABASE_URL,
        row_factory=dict_row,
        connect_timeout=DATABASE_CONNECT_TIMEOUT,
    )

    try:
        yield connection
    finally:
        connection.close()


def ping_database() -> dict:
    if not is_database_configured():
        return {
            "configured": False,
            "connected": False,
            "detail": "DATABASE_URL is not configured.",
        }

    try:
        with get_connection() as connection:
            with connection.cursor() as cursor:
                cursor.execute("SELECT 1 AS ok")
                cursor.fetchone()
    except Exception as exc:
        return {
            "configured": True,
            "connected": False,
            "detail": str(exc),
        }

    return {
        "configured": True,
        "connected": True,
        "detail": "PostgreSQL connection is healthy.",
    }


def get_or_create_user(
    firebase_uid: str,
    email: str | None = None,
    role: str = "user",
) -> dict:
    with get_connection() as connection:
        with connection.cursor() as cursor:
            cursor.execute(
                """
                INSERT INTO users (firebase_uid, email, role)
                VALUES (%s, %s, %s)
                ON CONFLICT (firebase_uid)
                DO UPDATE SET
                    email = COALESCE(EXCLUDED.email, users.email),
                    role = EXCLUDED.role
                RETURNING id, firebase_uid, email, role, created_at, updated_at
                """,
                (firebase_uid, email, role),
            )
            user = cursor.fetchone()

        connection.commit()

    return dict(user)


def get_or_create_demo_user() -> dict:
    return get_or_create_user(
        firebase_uid=DEMO_FIREBASE_UID,
        email=DEMO_USER_EMAIL,
        role=DEMO_USER_ROLE,
    )
