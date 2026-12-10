# Deployment

## Database (Supabase Postgres)
1. Create a Supabase project. Use only its Postgres database; the app doesn't use Supabase Auth or the Data API.
2. Copy the connection string (Session pooler, port 5432) and turn it into a SQLAlchemy URL:
   `postgresql+psycopg://postgres.<ref>:<password>@<host>:5432/postgres?sslmode=require`
3. Apply the schema, then load the seed:
   ```bash
   psql "$DIRECT_URL" -v ON_ERROR_STOP=1 -f backend/migrations/001_initial_schema.sql
   cd backend && YATRI_DATABASE_URL="..." uv run python -m scripts.manage seed
   ```
   The seed can be re-run safely. It replaces reference data and leaves users and trips alone.

> FastAPI connects with a privileged database role, which bypasses Row Level Security. Ownership is enforced in FastAPI queries (`WHERE id = :id AND user_id = :user_id`). Never give this connection string to the mobile app.

## API (FastAPI)
Any host that runs a container or Python works (Render, Railway, Fly.io, Cloud Run…). Before you pick one, check its free-tier sleep and cold-start behaviour.

- Build from the repo root: `docker build -f backend/Dockerfile -t yatri-api .`
- Environment (set as host secrets):
  `YATRI_ENV=demo`, `YATRI_DATABASE_URL`, `YATRI_JWT_SECRET` (`python -c "import secrets;print(secrets.token_urlsafe(48))"`),
  `YATRI_LLM_PROVIDER=gemini`, `YATRI_GEMINI_API_KEY`, optionally `YATRI_GEMINI_MODEL`, `YATRI_SHOW_UNREVIEWED_CONTENT=false`.
- `YATRI_ENV=demo` refuses to start with a weak JWT secret, or with Gemini selected and no key.
- The host must serve HTTPS. Check `https://<host>/api/v1/health`.
- Rate limits are in-memory, so run a **single instance**.

## Android build
The app is a native Java Android project in `app/`. The API URL is set at build time with the `yatriApiUrl` Gradle property. It's a public value and safe to bundle; the app holds no other server configuration.

1. Build an APK pointed at the deployed API:
   ```bash
   cd app && ./gradlew assembleDebug -PyatriApiUrl=https://<host>
   ```
   The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. For a signed release build, create a keystore in Android Studio (**Build → Generate Signed App Bundle / APK**) and build the `release` variant. Release builds allow HTTPS only.
2. Install it with `adb install -r app-debug.apk`, or copy the APK to the phone.
3. To roll back, install the previous APK. The API and DB are backward compatible within v1.

**Local development on a phone:** run the backend with `--host 0.0.0.0` and build with `-PyatriApiUrl=http://<laptop-LAN-IP>:8000`. Debug builds allow plain HTTP; release builds don't.
