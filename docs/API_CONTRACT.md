# FoodGuard B1 REST contract (for B2)

Base URL in Android debug: `http://10.0.2.2:8080/`. Backend listens on loopback only. JSON UTF-8. All dates use ISO `yyyy-MM-dd`; completion is an ISO instant. Calendar operations use `Asia/Shanghai` (configurable via `foodguard.zone`). Money is total batch purchase price in CNY, decimal with at most 2 fractional digits; quantity is positive decimal with at most 3. API enum strings are stable; UI translates them. No client-supplied user ID determines ownership.

## Routes

| Method | Path | Auth | Success |
|---|---|---|---|
| GET | /api/health | none | 200 existing B0 contract |
| POST | /api/auth/register | none | 201 AuthResponse |
| POST | /api/auth/login | none | 200 AuthResponse |
| GET | /api/foods | Bearer | 200 FoodView[] |
| POST | /api/foods | Bearer | 201 FoodView |
| GET | /api/foods/{id} | Bearer | 200 FoodView |
| PUT | /api/foods/{id} | Bearer | 200 FoodView |
| DELETE | /api/foods/{id} | Bearer | 204 empty |
| PATCH | /api/foods/{id}/status | Bearer | 200 FoodView |
| GET | /api/dashboard | Bearer | 200 Dashboard |
| GET | /api/history | Bearer | 200 FoodView[] |
| GET | /api/statistics | Bearer | 200 Statistics |

Register/login body: `{"username":"demo_user","password":"<user input>"}`. Username 3–32 letters/digits/underscore (Unicode allowed), case-insensitive, normalized to lowercase. Password 8–72 characters and at most 72 UTF-8 bytes; confirmation belongs to Android, not the backend. Successful register/login returns `{"token":"<JWT>","tokenType":"Bearer","expiresIn":86400,"userId":1,"username":"demo_user"}`. Send `Authorization: Bearer <JWT>` only on protected routes. Clear session on 401 and on logout. No refresh token or server-side revocation for this local MVP. JWT HS256 with issuer foodguard; default ephemeral key generated at process startup; restarting backend requires login again unless an operator sets `FOODGUARD_JWT_SECRET` to a securely generated Base64 key of >=32 bytes. Never commit or log it. HTTPS is required for external deployment; none is planned for this academic local demo.

## Food create/update input

```json
{"name":"牛奶","category":"DAIRY","storageLocation":"REFRIGERATED","quantity":1,"unit":"BOX","purchasePrice":8.50,"purchaseDate":"2026-12-25","expirationDate":"2026-12-28"}
```

Fields required. Name trimmed, maximum 100 characters. Purchase date cannot be future; expiration cannot precede purchase. Already expired batches can be recorded. Quantity 0.001–999999999.999; price 0–999999999.99. Response adds `id` (integer), `status`, `completedAt` (null if active), `daysLeft` (signed integer), `expiryStatus`. Example response for reference date 2026-12-25:

```json
{"id":1,"name":"牛奶","category":"DAIRY","storageLocation":"REFRIGERATED","quantity":1.000,"unit":"BOX","purchasePrice":8.50,"purchaseDate":"2026-12-25","expirationDate":"2026-12-28","status":"ACTIVE","completedAt":null,"daysLeft":3,"expiryStatus":"SOON"}
```

### Enum labels for Android (not API payload values)

- Category: FRUIT 水果, VEGETABLE 蔬菜, MEAT 肉类, SEAFOOD 水产, DAIRY 乳制品, EGGS 蛋类, GRAIN 粮食谷物, BEVERAGE 饮品, OTHER 其他.
- Storage: REFRIGERATED 冷藏, FROZEN 冷冻, ROOM_TEMPERATURE 常温.
- Unit: PIECE 个, BOX 盒, BAG 袋, BOTTLE 瓶, GRAM 克, KILOGRAM 千克, MILLILITER 毫升, LITER 升, PACK 包, OTHER 其他.
- Status: ACTIVE 在库, CONSUMED 已食用, WASTED 已浪费.
- Expiry: VALID 保质期内 (>3), SOON 即将过期 (1–3), TODAY 今日到期 (0), EXPIRED 已过期 (<0). Home can combine soonCount + todayCount for its near-expiry card; keep today distinct in item labels.

GET foods returns active only, sorted by non-expired first, expiration ascending, ID ascending; expired at the end. Optional combinable parameters `q` (case-insensitive substring on name), `category`, `storageLocation`, `expiryStatus`. Omit a parameter for all. Dashboard separates expired review items from non-expired FEFO recommendations. Expiry is derived from date, not safety advice. PATCH body `{"status":"CONSUMED"}` or `{"status":"WASTED"}` applies to the whole active batch, timestamp assigned server-side; no automatic transitions. Terminal batches immutable, not deletable, visible by own detail/history only. Recording an actual consumed batch is not a recommendation to consume it.

## Dashboard, history, statistics

Dashboard fields: `username`, `today`, `activeCount`, `validCount`, `soonCount`, `todayCount`, `expiredCount`, `recommendations` (up to 5 non-expired active batches), `expiredFoods` (up to 5 expired active batches for review), `consumedCount`, `wastedCount`, `utilizationRate` (current month, null when no completed batches). Inventory gives all items. Never put expired batches in consumption recommendations.

History is ordered by completion descending, ID descending. Optional `month=yyyy-MM` and `status=CONSUMED|WASTED`; without month returns all completed records. GET statistics accepts optional `month=yyyy-MM`, default current month. Statistics payload:

```json
{"month":"2026-12","consumedCount":1,"wastedCount":1,"utilizationRate":50.0,"totalLoss":7.50,"weeklyTrend":[{"week":1,"startDate":"2026-12-01","endDate":"2026-12-07","consumedCount":0,"wastedCount":0},{"week":2,"startDate":"2026-12-08","endDate":"2026-12-14","consumedCount":0,"wastedCount":0},{"week":3,"startDate":"2026-12-15","endDate":"2026-12-21","consumedCount":0,"wastedCount":0},{"week":4,"startDate":"2026-12-22","endDate":"2026-12-28","consumedCount":1,"wastedCount":1},{"week":5,"startDate":"2026-12-29","endDate":"2026-12-31","consumedCount":0,"wastedCount":0}],"wasteByCategory":[{"category":"FRUIT","wastedCount":1,"loss":7.50,"percentage":100.0}]}
```

Months selected by completion time in configured timezone; utilization = consumed/(consumed+wasted)*100 rounded to 1 decimal, null if no data. Loss = exact decimal sum of wasted batch total prices. Weeks cover days 1–7, 8–14, 15–21, 22–28, 29–end (if present). Category percentages based on wasted value; null when total loss zero. Donut uses counts. No invented savings metrics. Chart must handle 4 or 5 intervals and empty lists. Percentages can sum to slightly off 100 due to rounding.

## Errors

JSON `{"code":"VALIDATION_ERROR","message":"Invalid input","fields":{"name":"INVALID_VALUE"}}`. Fields may be empty. Translate stable codes into Chinese on Android; never display raw exception/stack trace. 400 invalid input/date/month/status/format; 401 missing/expired/bad JWT or invalid credentials; 403 forbidden; 404 FOOD_NOT_FOUND (including other owners); 409 USERNAME_TAKEN, BATCH_COMPLETED or CONCURRENT_MODIFICATION. Retry GET on transient errors; don't automatically retry writes. No password hash or internal JPA object in responses.

## Acceptance status

Contract and source prepared; integration tests and runtime verification must be run on the owner's machine before B1 is accepted. B0 health remains public and unchanged. Android B0 is not modified in this batch.


## B1 Validation Results - 2026-12-25

Status: TECHNICALLY ACCEPTED

- Package application exit code: 0.
- Maven clean verify: BUILD SUCCESS.
- Backend validation exit code: 0.
- Backend tests: 12/12 passed.
- Failures: 0.
- Errors: 0.
- Skipped: 0.
- FilePersistenceIntegrationTest: 1/1.
- FoodApiIntegrationTest: 6/6.
- FoodRulesTest: 3/3.
- HealthIntegrationTest: 2/2.
- Build and test duration: 51.378 seconds.
- Main Java source files compiled: 18.
- Live health endpoint: HTTP 200.
- Unauthenticated inventory request: HTTP 401.
- Persistent H2 database: verified.
- Restart persistence integration test: passed.
- Android B0 source unchanged.
- Previous Android baseline: 9/9 passed.

All planned B1 automated tests passed.
No known blocking backend defects.
Android business flows remain subject to B2/B3 validation.

Next batch: B2 - Complete native Android frontend.
