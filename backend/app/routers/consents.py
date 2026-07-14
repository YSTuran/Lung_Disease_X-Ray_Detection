from fastapi import APIRouter, Depends, HTTPException, status

from ..auth import get_current_user
from ..consent import add_consent, list_consents
from ..schemas import ConsentCreate, ConsentResponse

router = APIRouter(prefix="/consents", tags=["Consent"])


@router.get(
    "",
    response_model=list[ConsentResponse],
    summary="Kullanicinin KVKK onay kayitlarini listeler.",
)
def consents(current_user: dict = Depends(get_current_user)):
    return list_consents(current_user)


@router.post(
    "",
    response_model=ConsentResponse,
    status_code=status.HTTP_201_CREATED,
    summary="KVKK aydinlatma veya acik riza kaydi olusturur.",
)
def consent_create(
    consent_data: ConsentCreate,
    current_user: dict = Depends(get_current_user),
):
    try:
        return add_consent(
            consent_type=consent_data.consent_type,
            consent_version=consent_data.consent_version,
            accepted=consent_data.accepted,
            user=current_user,
        )
    except ValueError as exc:
        raise HTTPException(status_code=400, detail=str(exc)) from exc
