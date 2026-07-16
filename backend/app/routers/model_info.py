from fastapi import APIRouter

from ..schemas import ModelInfoResponse

router = APIRouter(tags=["Model"])


@router.get(
    "/model-info",
    response_model=ModelInfoResponse,
    summary="Yuklu model hakkinda teknik bilgi dondurur.",
)
def model_info():
    from ..model import get_model_info

    return get_model_info()
