from fastapi import APIRouter, Depends, HTTPException

from ..auth import get_current_user
from ..history import (
    delete_all_history_records,
    delete_history_record,
    get_history_record,
    list_history,
)
from ..schemas import DeleteHistoryResponse, PredictionRecord

router = APIRouter(prefix="/history", tags=["History"])


@router.get(
    "",
    response_model=list[PredictionRecord],
    summary="Kullanicinin tahmin gecmisini listeler.",
)
def history(current_user: dict = Depends(get_current_user)):
    return list_history(current_user)


@router.delete(
    "",
    response_model=DeleteHistoryResponse,
    summary="Kullanicinin tum tahmin gecmisini siler.",
)
def history_delete_all(current_user: dict = Depends(get_current_user)):
    deleted_count = delete_all_history_records(current_user)
    return {"deleted": True, "deleted_count": deleted_count}


@router.get(
    "/{prediction_id}",
    response_model=PredictionRecord,
    summary="Tek bir tahmin kaydini dondurur.",
)
def history_detail(
    prediction_id: str,
    current_user: dict = Depends(get_current_user),
):
    record = get_history_record(prediction_id, current_user)

    if record is None:
        raise HTTPException(status_code=404, detail="Prediction history record not found.")

    return record


@router.delete(
    "/{prediction_id}",
    response_model=DeleteHistoryResponse,
    summary="Tek bir tahmin kaydini siler.",
)
def history_delete(
    prediction_id: str,
    current_user: dict = Depends(get_current_user),
):
    deleted = delete_history_record(prediction_id, current_user)

    if not deleted:
        raise HTTPException(status_code=404, detail="Prediction history record not found.")

    return {"deleted": True, "id": prediction_id}
