"""Backend configuration. All secrets live in environment variables, never in the app."""

from functools import lru_cache
from pathlib import Path
from typing import Literal

from pydantic import model_validator
from pydantic_settings import BaseSettings, SettingsConfigDict

REPO_ROOT = Path(__file__).resolve().parents[2]


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_file=".env", env_prefix="YATRI_", extra="ignore")

    env: Literal["local", "test", "demo", "production"] = "local"
    database_url: str = "sqlite:///./yatri.db"
    jwt_secret: str = "local-dev-secret-change-me-local-dev-secret"
    jwt_algorithm: Literal["HS256"] = "HS256"
    jwt_issuer: str = "yatri-api"
    access_token_minutes: int = 60

    llm_provider: Literal["gemini", "mock"] = "mock"
    gemini_api_key: str | None = None
    gemini_model: str = "gemini-2.5-flash"
    llm_timeout_seconds: float = 45.0

    max_trip_days: int = 7
    supported_traveller_category: str = "domestic_indian"
    # Local/dev builds show seed rows still awaiting team review, labelled as such.
    # Set to false for the demo once the second reviewer has approved the content.
    show_unreviewed_content: bool = True
    seed_dir: Path = REPO_ROOT / "data" / "seed"
    cors_origins: list[str] = ["*"]

    auth_rate_limit_per_minute: int = 10
    generate_rate_limit_per_hour: int = 10

    @model_validator(mode="after")
    def _check_secrets(self) -> "Settings":
        if self.env in ("demo", "production"):
            if len(self.jwt_secret) < 32 or "change-me" in self.jwt_secret:
                raise ValueError("YATRI_JWT_SECRET must be a random value of 32+ characters")
            if self.llm_provider == "gemini" and not self.gemini_api_key:
                raise ValueError("YATRI_GEMINI_API_KEY is required when YATRI_LLM_PROVIDER=gemini")
        return self


@lru_cache
def get_settings() -> Settings:
    return Settings()
