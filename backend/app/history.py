from typing import Any

from psycopg.types.json import Jsonb

from .database import get_connection


def _resolve_user(user: dict | None) -> dict:
    if user is None:
        raise ValueError("Authenticated user is required.")

    return user


def add_history_record(record: dict[str, Any], user: dict | None = None) -> dict[str, Any]:
    user = _resolve_user(user)

    with get_connection() as connection:
        with connection.cursor() as cursor:
            cursor.execute(
                """
                INSERT INTO predictions (
                    id,
                    user_id,
                    prediction,
                    confidence,
                    probabilities,
                    risk_level,
                    low_confidence,
                    warning,
                    privacy_note,
                    model_name,
                    model_version,
                    model_file,
                    input_width,
                    input_height,
                    inference_time_ms,
                    image_stored,
                    original_filename_stored,
                    file_extension
                )
                VALUES (
                    %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s
                )
                RETURNING
                    id,
                    prediction,
                    confidence,
                    probabilities,
                    risk_level,
                    low_confidence,
                    warning,
                    privacy_note,
                    model_name,
                    model_version,
                    model_file,
                    input_width,
                    input_height,
                    inference_time_ms,
                    image_stored,
                    original_filename_stored,
                    file_extension,
                    created_at
                """,
                (
                    record["id"],
                    user["id"],
                    record["prediction"],
                    record["confidence"],
                    Jsonb(record["probabilities"]),
                    record.get("risk_level"),
                    record.get("low_confidence", False),
                    record.get("warning"),
                    record["privacy_note"],
                    record["model_name"],
                    record["model_version"],
                    record["model_file"],
                    record["input_width"],
                    record["input_height"],
                    record["inference_time_ms"],
                    record["image_stored"],
                    record["original_filename_stored"],
                    record["file_extension"],
                ),
            )
            saved_record = cursor.fetchone()

        connection.commit()

    return _serialize_record(saved_record)


def list_history(user: dict | None = None) -> list[dict[str, Any]]:
    user = _resolve_user(user)

    with get_connection() as connection:
        with connection.cursor() as cursor:
            cursor.execute(
                """
                SELECT
                    id,
                    prediction,
                    confidence,
                    probabilities,
                    risk_level,
                    low_confidence,
                    warning,
                    privacy_note,
                    model_name,
                    model_version,
                    model_file,
                    input_width,
                    input_height,
                    inference_time_ms,
                    image_stored,
                    original_filename_stored,
                    file_extension,
                    created_at
                FROM predictions
                WHERE user_id = %s
                ORDER BY created_at DESC
                """,
                (user["id"],),
            )
            records = cursor.fetchall()

    return [_serialize_record(record) for record in records]


def get_history_record(
    prediction_id: str,
    user: dict | None = None,
) -> dict[str, Any] | None:
    user = _resolve_user(user)

    with get_connection() as connection:
        with connection.cursor() as cursor:
            cursor.execute(
                """
                SELECT
                    id,
                    prediction,
                    confidence,
                    probabilities,
                    risk_level,
                    low_confidence,
                    warning,
                    privacy_note,
                    model_name,
                    model_version,
                    model_file,
                    input_width,
                    input_height,
                    inference_time_ms,
                    image_stored,
                    original_filename_stored,
                    file_extension,
                    created_at
                FROM predictions
                WHERE user_id = %s AND id = %s
                """,
                (user["id"], prediction_id),
            )
            record = cursor.fetchone()

    if record is None:
        return None

    return _serialize_record(record)


def delete_history_record(prediction_id: str, user: dict | None = None) -> bool:
    user = _resolve_user(user)

    with get_connection() as connection:
        with connection.cursor() as cursor:
            cursor.execute(
                """
                DELETE FROM predictions
                WHERE user_id = %s AND id = %s
                """,
                (user["id"], prediction_id),
            )
            deleted = cursor.rowcount > 0

        connection.commit()

    return deleted


def delete_all_history_records(user: dict | None = None) -> int:
    user = _resolve_user(user)

    with get_connection() as connection:
        with connection.cursor() as cursor:
            cursor.execute(
                """
                DELETE FROM predictions
                WHERE user_id = %s
                """,
                (user["id"],),
            )
            deleted_count = cursor.rowcount

        connection.commit()

    return deleted_count


def _serialize_record(record: dict[str, Any]) -> dict[str, Any]:
    return {
        "id": str(record["id"]),
        "prediction": record["prediction"],
        "confidence": float(record["confidence"]),
        "probabilities": record["probabilities"],
        "risk_level": record.get("risk_level"),
        "low_confidence": record.get("low_confidence", False),
        "warning": record.get("warning"),
        "privacy_note": record["privacy_note"],
        "model_name": record["model_name"],
        "model_version": record["model_version"],
        "model_file": record["model_file"],
        "input_size": {
            "width": record["input_width"],
            "height": record["input_height"],
        },
        "inference_time_ms": record["inference_time_ms"],
        "image_stored": record["image_stored"],
        "original_filename_stored": record["original_filename_stored"],
        "saved_as": None,
        "file_extension": record["file_extension"],
        "created_at": record["created_at"].isoformat(),
    }
