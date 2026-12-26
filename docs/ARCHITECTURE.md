# Architecture

Repository root is Android Gradle project; backend/ independent Maven project, not a Gradle module. Android: Compose/Material 3, ViewModel/StateFlow, Repository, Retrofit/OkHttp/Gson. Backend: Java 17, Spring Boot REST, Controller/Service/Repository, Spring Data JPA, H2. Debug-only HTTP to emulator alias 10.0.2.2:8080; backend loopback only. No authentication in B0; B1 Spring Security, BCrypt and JWT, isolated ownership, no secrets/logged bodies.

## Data model (implemented in B1)
users: id PK, username unique, password_hash, created_at. food_batches: id PK, user_id FK, name, category, storage_location, quantity DECIMAL, unit, purchase_price DECIMAL, purchase_date DATE, expiration_date DATE, status, completed_at. One-to-many. Categories/units/locations predefined; history queries terminal rows; expiry dynamically calculated.

## Implemented API (B0/B1)
- GET /api/health (B0): 200 {"status":"UP","application":"foodguard"}
- POST /api/auth/register, POST /api/auth/login
- GET /api/foods, POST /api/foods
- GET /api/foods/{id}, PUT /api/foods/{id}, DELETE /api/foods/{id}
- PATCH /api/foods/{id}/status
- GET /api/dashboard, GET /api/history, GET /api/statistics

Use DTO validation, authenticated user identity from token (never trust client user ID), consistent errors. The accepted REST contract is in API_CONTRACT.md. Test data isolated using active test profile; development H2 file persists in backend/data. Health endpoint checks API identity, not DB availability by itself; separate database validation required.

## Visual baseline
Stitch nine screens + v0 five references. Primary #245C42, secondary #D2FBBF, background #F5F8F3, surface #FFFFFF, text #17251D, warning #E5A23B, error #C94C4C, outline #E0E7DF, muted #738078 (use accessible foregrounds). Light theme first; no dynamic wallpaper colors.


## B1 additions
Spring Security Bearer JWT, BCrypt credentials, two JPA entities (users and food_batches), per-owner repositories, transactional services and DTO-only controllers. H2 file mode retained; in-memory and isolated file restart tests. See [API contract](API_CONTRACT.md). Android unchanged.

## B2 Android frontend
Java 17 / Spring Boot 4.1.3 and H2 2.4.240 remain the accepted backend. Android uses one Activity-scoped FoodGuardViewModel, FoodRepositoryImpl in data/repository/FoodRepository.kt and FoodApiService. Separate authentication and authenticated Navigation Compose hosts; JWT remains in memory. Nine native screens, Chinese UI, real API data. B2 remains pending manual functional and visual acceptance.
