import logging

from fastapi import APIRouter, FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.config import get_settings
from app.errors import install_error_handlers
from app.routers import auth, destinations, trips

API_PREFIX = "/api/v1"


class MethodOverrideMiddleware:
    """Lets clients whose HTTP stack can't send PATCH (java.net.HttpURLConnection)
    send POST + `X-HTTP-Method-Override: PATCH`. Only POST -> PATCH is allowed."""

    def __init__(self, app):
        self.app = app

    async def __call__(self, scope, receive, send):
        if scope["type"] == "http" and scope["method"] == "POST":
            for name, value in scope.get("headers", []):
                if name == b"x-http-method-override" and value.strip().upper() == b"PATCH":
                    scope = dict(scope, method="PATCH")
                    break
        await self.app(scope, receive, send)


def create_app() -> FastAPI:
    settings = get_settings()
    logging.basicConfig(level=logging.INFO)
    app = FastAPI(title="Yatri API", version="0.1.0")
    install_error_handlers(app)
    app.add_middleware(MethodOverrideMiddleware)
    app.add_middleware(
        CORSMiddleware,
        allow_origins=settings.cors_origins,
        allow_methods=["*"],
        allow_headers=["Authorization", "Content-Type"],
    )

    api = APIRouter(prefix=API_PREFIX)

    @api.get("/health", tags=["health"])
    def health():
        return {"status": "ok", "env": settings.env, "llm_provider": settings.llm_provider}

    api.include_router(auth.router)
    api.include_router(destinations.router)
    api.include_router(trips.router)
    app.include_router(api)
    return app


app = create_app()
