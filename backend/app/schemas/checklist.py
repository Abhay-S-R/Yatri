import uuid
from typing import Literal

from pydantic import BaseModel, ConfigDict, Field


class ChecklistItemOut(BaseModel):
    id: uuid.UUID
    kind: Literal["packing", "permit", "document"]
    category: str
    label: str
    reason: str | None
    checked: bool
    source_kind: Literal["rule", "curated", "user"]


class ChecklistPatchIn(BaseModel):
    model_config = ConfigDict(extra="forbid")
    checked: bool


class ChecklistCreateIn(BaseModel):
    model_config = ConfigDict(extra="forbid", str_strip_whitespace=True)
    label: str = Field(min_length=1, max_length=120)
    category: str = Field(default="my items", min_length=1, max_length=40)
