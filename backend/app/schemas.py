from pydantic import BaseModel, Field


class MessageResponse(BaseModel):
    message: str


class DatabaseStatus(BaseModel):
    configured: bool
    connected: bool
    detail: str


class HealthResponse(BaseModel):
    status: str
    model_loaded: bool
    database: DatabaseStatus


class AuthMeResponse(BaseModel):
    id: str
    firebase_uid: str
    email: str | None
    role: str


class ProfileUpdate(BaseModel):
    display_name: str | None = Field(default=None, max_length=100)
    institution: str | None = Field(default=None, max_length=150)
    title: str | None = Field(default=None, max_length=100)


class ProfileResponse(BaseModel):
    display_name: str | None
    role: str
    institution: str | None
    title: str | None
    privacy_mode: str
    updated_at: str | None


class DeleteAccountResponse(BaseModel):
    deleted: bool
    firebase_user_deleted: bool
    detail: str


class ConsentCreate(BaseModel):
    consent_type: str = Field(
        examples=["privacy_notice"],
        description="One of: privacy_notice, explicit_consent, terms",
    )
    consent_version: str = Field(examples=["v1.0"])
    accepted: bool


class ConsentResponse(BaseModel):
    id: str
    consent_type: str
    consent_version: str
    accepted: bool
    created_at: str


class InputSize(BaseModel):
    width: int
    height: int


class ModelInfoResponse(BaseModel):
    model_name: str
    model_version: str
    classes: list[str]
    input_size: InputSize
    device: str
    model_file: str
    model_loaded: bool


class PredictionRecord(BaseModel):
    id: str
    prediction: str
    confidence: float
    probabilities: dict[str, float]
    risk_level: str | None
    low_confidence: bool
    warning: str | None
    privacy_note: str
    model_name: str
    model_version: str
    model_file: str
    input_size: InputSize
    inference_time_ms: float | None
    image_stored: bool
    original_filename_stored: bool
    saved_as: str | None
    file_extension: str | None
    created_at: str


class DeleteHistoryResponse(BaseModel):
    deleted: bool
    deleted_count: int | None = None
    id: str | None = None
