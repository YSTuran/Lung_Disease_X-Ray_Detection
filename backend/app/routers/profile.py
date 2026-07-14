from fastapi import APIRouter, Depends, HTTPException

from ..auth import get_current_user
from ..profile import get_profile, update_profile
from ..schemas import ProfileResponse, ProfileUpdate

router = APIRouter(prefix="/profile", tags=["Profile"])


@router.get(
    "",
    response_model=ProfileResponse,
    summary="Kullanici profilini dondurur.",
)
def profile(current_user: dict = Depends(get_current_user)):
    return get_profile(current_user)


@router.put(
    "",
    response_model=ProfileResponse,
    summary="Kullanici profilini gunceller.",
)
def profile_update(
    profile_data: ProfileUpdate,
    current_user: dict = Depends(get_current_user),
):
    if hasattr(profile_data, "model_dump"):
        update_data = profile_data.model_dump(exclude_none=True)
    else:
        update_data = profile_data.dict(exclude_none=True)

    if not update_data:
        raise HTTPException(status_code=400, detail="No profile fields provided.")

    return update_profile(update_data, current_user)
