# FoodGuard MVP specification

## Goal and scope
Native Android app with a real REST backend and persistent H2; Chinese UI. Track household food batches, recorded expiry dates and waste. No camera/barcode recognition, images upload, external AI, payments, family sharing, cloud, offline sync, push notifications or partial consumption. In-app expiry alerts only.

## Screens (B2)
Login, registration, home, inventory, add food, food details, edit food (shared form), history, statistics. Four bottom destinations: 首页 / 库存 / 历史 / 统计. Hide bottom bar on auth, form and detail. Stitch primary; dark green home summary and adaptive paired fields from v0. Provide loading/error/empty states, confirmation for destructive actions and Chinese validation. Dates yyyy-MM-dd. Expired items separated from consumption recommendations.

## Functions (B1/B2)
Register/login, authenticated per-user CRUD of active batches, search, combinable category/location/expiry filters, FEFO sorting, mark whole batch consumed or wasted, history and monthly analytics. Predefined categories, units and locations (冷藏/冷冻/常温). Record name, category, location, positive quantity, unit, total purchase price CNY, purchase date and expiry date. No implicit consumption or disposal. Expiration date is not a guarantee of food safety.

## Rules
Lifecycle ACTIVE -> CONSUMED or WASTED, terminal batches in history. Delete only active batches. Expiry is derived from date: >3 days valid, 1–3 soon, 0 today, <0 expired. FEFO sorts non-expired active batches by expiry ascending (stable ID tie-break); expired batches listed separately. Utilization = consumed / (consumed + wasted) * 100 by batch count, no data when denominator is zero. Loss = sum of wasted batch purchase prices using BigDecimal. Monthly statistics grouped by completion date; weekly intervals cover entire selected month, category distribution based on wasted value. Users may only access their own records.

## Academic deliverables
Android source and APK, backend source, report in Chinese, real test evidence and AI interactions. Report addresses engineering standards/privacy/IP (6.1), environmental/social impact (7.2), cost/management (11.2) and interdisciplinary engineering/innovation (3.3). No invented tests or screenshots.
