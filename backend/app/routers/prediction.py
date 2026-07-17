from datetime import datetime, timezone
from io import BytesIO
from pathlib import Path
from time import perf_counter
from uuid import uuid4

from fastapi import APIRouter, Depends, File, HTTPException, UploadFile
from fastapi.concurrency import run_in_threadpool
from PIL import Image, UnidentifiedImageError

from ..auth import get_current_user
from ..config import (
    INPUT_SIZE,
    MAX_UPLOAD_SIZE_BYTES,
    MODEL_NAME,
    MODEL_PATH,
    MODEL_VERSION,
    STORE_UPLOADED_IMAGES,
    UPLOAD_DIR,
)
from ..history import add_history_record
from ..schemas import PredictionRecord

router = APIRouter(tags=["Prediction"])

ALLOWED_EXTENSIONS = {".jpg", ".jpeg", ".png", ".bmp", ".webp"}


def calculate_risk_level(prediction: str, confidence: float) -> str:
    if prediction == "normal":
        return "low"

    if confidence >= 0.80:
        return "high"

    if confidence >= 0.60:
        return "medium"

    return "low"


def run_model_prediction(image: Image.Image):
    from ..model import predict

    return predict(image)


@router.post(
    "/predict",
    response_model=PredictionRecord,
    summary="Yuklenen tek bir rontgen goruntusunu analiz eder.",
)
async def predict_xray(
    file: UploadFile = File(...),
    current_user: dict = Depends(get_current_user),
):
    suffix = Path(file.filename or "").suffix.lower()

    if suffix and suffix not in ALLOWED_EXTENSIONS:
        raise HTTPException(
            status_code=400,
            detail="Unsupported file type. Please upload jpg, jpeg, png, bmp, or webp.",
        )

    contents = await file.read()

    if not contents:
        raise HTTPException(status_code=400, detail="Uploaded file is empty.")

    if len(contents) > MAX_UPLOAD_SIZE_BYTES:
        raise HTTPException(
            status_code=400,
            detail="File is too large. Maximum allowed size is 10 MB.",
        )

    try:
        image = Image.open(BytesIO(contents))
        image.load()
    except (UnidentifiedImageError, OSError):
        raise HTTPException(status_code=400, detail="Uploaded file is not a valid image.")

    saved_name = None

    if STORE_UPLOADED_IMAGES:
        UPLOAD_DIR.mkdir(parents=True, exist_ok=True)
        saved_name = f"{uuid4().hex}{suffix or '.png'}"
        saved_path = UPLOAD_DIR / saved_name
        saved_path.write_bytes(contents)

    try:
        started_at = perf_counter()
        result = await run_in_threadpool(run_model_prediction, image)
        inference_time_ms = round((perf_counter() - started_at) * 1000, 2)
    except Exception as exc:
        raise HTTPException(status_code=500, detail=f"Prediction failed: {exc}") from exc

    record = {
        "id": str(uuid4()),
        "file_extension": suffix or None,
        "original_filename_stored": False,
        "prediction": result["prediction"],
        "confidence": result["confidence"],
        "probabilities": result["probabilities"],
        "risk_level": calculate_risk_level(result["prediction"], result["confidence"]),
        "low_confidence": result["confidence"] < 0.60,
        "warning": "Low confidence prediction. Expert review recommended."
        if result["confidence"] < 0.60
        else None,
        "privacy_note": "Uploaded image was processed in memory and not stored.",
        "model_name": MODEL_NAME,
        "model_version": MODEL_VERSION,
        "model_file": MODEL_PATH.name,
        "input_width": INPUT_SIZE[0],
        "input_height": INPUT_SIZE[1],
        "inference_time_ms": inference_time_ms,
        "image_stored": STORE_UPLOADED_IMAGES,
        "saved_as": saved_name,
        "created_at": datetime.now(timezone.utc).isoformat(),
    }

    return await run_in_threadpool(add_history_record, record, current_user)
