from fastapi import APIRouter, Depends

from ..auth import get_current_user
from ..schemas import AuthMeResponse

router = APIRouter(prefix="/auth", tags=["Authentication"])


@router.get(
    "/me",
    response_model=AuthMeResponse,
    summary="Firebase token ile giris yapan kullaniciyi dondurur.",
)
def auth_me(current_user: dict = Depends(get_current_user)):
    return {
        "id": str(current_user["id"]),
        "firebase_uid": current_user["firebase_uid"],
        "email": current_user["email"],
        "role": current_user["role"],
    }
