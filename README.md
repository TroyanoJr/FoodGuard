# FoodGuard | 食物保鲜助手

Academic native Android application for household food inventory, expiration tracking and food waste analysis. Chinese UI; independent of LearnDSAndAlgorithm.

## Run locally
- Android: open the repository root in Android Studio, sync Gradle, launch the debug app on an Android emulator. Minimum API 24. From PowerShell: `./gradlew.bat :app:testDebugUnitTest :app:assembleDebug`.
- Backend: Java 17 on PATH (or JAVA_HOME), then `cd backend` and `./mvnw.cmd clean verify`. Start with `java -jar target/foodguard-1.0.0-SNAPSHOT.jar` **from backend/**. The local server binds to 127.0.0.1:8080. Emulator uses `http://10.0.2.2:8080/`. Debug HTTP only; not a public deployment.
- Check `GET http://127.0.0.1:8080/api/health`; expected HTTP 200, status UP and application foodguard.
- H2 file: `backend/data/foodguard.mv.db`. Tests use in-memory H2. Do not share database files or secrets.

## Project status
See `docs/IMPLEMENTATION_STATUS.md`. B0 is only the technical foundation, not the finished MVP. B1 backend and B2 frontend are pending.

Design references: `docs/design/stitch/` (primary) and `docs/design/v0/` (limited approved additions). See `docs/PROJECT_SPEC.md` and `docs/ARCHITECTURE.md`.


## B1 functional backend
See [REST API contract](docs/API_CONTRACT.md). Run from backend/ with Java 17 and Maven Wrapper. JWT keys are ephemeral by default; re-login after a server restart. No secrets committed. B1 validation pending until the owner runs the tests.
