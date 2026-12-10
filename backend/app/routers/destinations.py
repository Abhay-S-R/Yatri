from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session

from app.config import Settings, get_settings
from app.db.connection import get_session
from app.schemas.destinations import DestinationDetail, DestinationSummary
from app.services import destinations as svc

router = APIRouter(prefix="/destinations", tags=["destinations"])


@router.get("", response_model=list[DestinationSummary])
def list_destinations(
    db: Session = Depends(get_session), settings: Settings = Depends(get_settings)
):
    return svc.list_destinations(db, settings)


@router.get("/{destination_id}", response_model=DestinationDetail)
def get_destination(
    destination_id: str,
    db: Session = Depends(get_session),
    settings: Settings = Depends(get_settings),
):
    return svc.get_detail(db, settings, destination_id)
