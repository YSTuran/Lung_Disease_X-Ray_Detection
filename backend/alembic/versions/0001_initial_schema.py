"""initial schema

Revision ID: 0001_initial_schema
Revises:
Create Date: 2026-07-14
"""

from typing import Sequence, Union

from alembic import op


revision: str = "0001_initial_schema"
down_revision: Union[str, None] = None
branch_labels: Union[str, Sequence[str], None] = None
depends_on: Union[str, Sequence[str], None] = None


def upgrade() -> None:
    op.execute("CREATE EXTENSION IF NOT EXISTS pgcrypto")

    op.execute(
        """
        CREATE TABLE IF NOT EXISTS users (
            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
            firebase_uid TEXT NOT NULL UNIQUE,
            email TEXT UNIQUE,
            role TEXT NOT NULL DEFAULT 'user',
            created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
            updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

            CONSTRAINT users_role_check
                CHECK (role IN ('user', 'doctor', 'admin'))
        )
        """
    )

    op.execute(
        """
        CREATE TABLE IF NOT EXISTS profiles (
            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
            user_id UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
            display_name TEXT,
            institution TEXT,
            title TEXT,
            created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
            updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
        )
        """
    )

    op.execute(
        """
        CREATE TABLE IF NOT EXISTS predictions (
            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
            user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,

            prediction TEXT NOT NULL,
            confidence DOUBLE PRECISION NOT NULL,
            probabilities JSONB NOT NULL,

            risk_level TEXT,
            low_confidence BOOLEAN NOT NULL DEFAULT FALSE,
            warning TEXT,
            privacy_note TEXT NOT NULL DEFAULT 'Uploaded image was processed in memory and not stored.',

            model_name TEXT NOT NULL,
            model_version TEXT NOT NULL,
            model_file TEXT NOT NULL,
            input_width INTEGER NOT NULL,
            input_height INTEGER NOT NULL,
            inference_time_ms DOUBLE PRECISION,

            image_stored BOOLEAN NOT NULL DEFAULT FALSE,
            original_filename_stored BOOLEAN NOT NULL DEFAULT FALSE,
            file_extension TEXT,

            created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

            CONSTRAINT predictions_confidence_check
                CHECK (confidence >= 0 AND confidence <= 1),

            CONSTRAINT predictions_probabilities_check
                CHECK (jsonb_typeof(probabilities) = 'object'),

            CONSTRAINT predictions_risk_level_check
                CHECK (risk_level IS NULL OR risk_level IN ('low', 'medium', 'high')),

            CONSTRAINT predictions_inference_time_check
                CHECK (inference_time_ms IS NULL OR inference_time_ms >= 0),

            CONSTRAINT predictions_no_image_storage_check
                CHECK (image_stored = FALSE AND original_filename_stored = FALSE)
        )
        """
    )

    op.execute(
        """
        CREATE TABLE IF NOT EXISTS consent_logs (
            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
            user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
            consent_type TEXT NOT NULL,
            consent_version TEXT NOT NULL,
            accepted BOOLEAN NOT NULL,
            created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

            CONSTRAINT consent_logs_type_check
                CHECK (consent_type IN ('privacy_notice', 'explicit_consent', 'terms'))
        )
        """
    )

    op.execute("CREATE INDEX IF NOT EXISTS idx_users_firebase_uid ON users(firebase_uid)")
    op.execute("CREATE INDEX IF NOT EXISTS idx_profiles_user_id ON profiles(user_id)")
    op.execute("CREATE INDEX IF NOT EXISTS idx_predictions_user_id ON predictions(user_id)")
    op.execute("CREATE INDEX IF NOT EXISTS idx_predictions_created_at ON predictions(created_at DESC)")
    op.execute("CREATE INDEX IF NOT EXISTS idx_predictions_prediction ON predictions(prediction)")
    op.execute("CREATE INDEX IF NOT EXISTS idx_consent_logs_user_id ON consent_logs(user_id)")
    op.execute("CREATE INDEX IF NOT EXISTS idx_consent_logs_created_at ON consent_logs(created_at DESC)")

    op.execute(
        """
        CREATE OR REPLACE FUNCTION set_updated_at()
        RETURNS TRIGGER AS $$
        BEGIN
            NEW.updated_at = NOW();
            RETURN NEW;
        END;
        $$ LANGUAGE plpgsql
        """
    )

    op.execute("DROP TRIGGER IF EXISTS set_users_updated_at ON users")
    op.execute(
        """
        CREATE TRIGGER set_users_updated_at
        BEFORE UPDATE ON users
        FOR EACH ROW
        EXECUTE FUNCTION set_updated_at()
        """
    )

    op.execute("DROP TRIGGER IF EXISTS set_profiles_updated_at ON profiles")
    op.execute(
        """
        CREATE TRIGGER set_profiles_updated_at
        BEFORE UPDATE ON profiles
        FOR EACH ROW
        EXECUTE FUNCTION set_updated_at()
        """
    )


def downgrade() -> None:
    op.execute("DROP TRIGGER IF EXISTS set_profiles_updated_at ON profiles")
    op.execute("DROP TRIGGER IF EXISTS set_users_updated_at ON users")
    op.execute("DROP FUNCTION IF EXISTS set_updated_at()")
    op.execute("DROP TABLE IF EXISTS consent_logs")
    op.execute("DROP TABLE IF EXISTS predictions")
    op.execute("DROP TABLE IF EXISTS profiles")
    op.execute("DROP TABLE IF EXISTS users")
