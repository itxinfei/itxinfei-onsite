> 说明：本文含内网环境地址，仅作演示 / 联调参考。

<div align="center">

<img src="docs/brand/banner.png" width="100%" alt="ITXINFEI HOMECARE" />

<p><b>On-site massage &amp; wellness</b>　Customer, therapist and merchant meet inside one order</p>

<p><code>M1 in progress</code>　Spring Boot 4.0.10 + JDK 25　uni-app / Vue 3 + TypeScript　MySQL 8.0</p>
<p>
  <b>GitHub Pages</b>　
  <a href="https://itxinfei.github.io/itxinfei-onsite/"><b>🌐 Home</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-onsite/demo/admin/"><b>🖥 Admin Demo</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-onsite/demo/merchant/"><b>🏪 Merchant Demo</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-onsite/demo/therapist/"><b>💆 Therapist Demo</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-onsite/demo/user/"><b>📱 User Demo</b></a>
</p>

<p>
  <b>Cloudflare</b>　
  <a href="https://itxinfei-onsite.pages.dev/"><b>🌐 Home</b></a> ·
  <a href="https://itxinfei-onsite.pages.dev/demo/admin/"><b>🖥 Admin Demo</b></a> ·
  <a href="https://itxinfei-onsite.pages.dev/demo/merchant/"><b>🏪 Merchant Demo</b></a> ·
  <a href="https://itxinfei-onsite.pages.dev/demo/therapist/"><b>💆 Therapist Demo</b></a> ·
  <a href="https://itxinfei-onsite.pages.dev/demo/user/"><b>📱 User Demo</b></a>
</p>

<p>
  <a href="https://gitee.com/itxinfei/itxinfei-onsite/stargazers"><img src="https://gitee.com/itxinfei/itxinfei-onsite/badge/star.svg?theme=gvp" alt="star" /></a>
  <a href="https://gitee.com/itxinfei/itxinfei-onsite/members"><img src="https://gitee.com/itxinfei/itxinfei-onsite/badge/fork.svg?theme=gvp" alt="fork" /></a>
  <img src="https://img.shields.io/badge/license-AGPL--3.0-blue" alt="License" />
  <img src="https://img.shields.io/badge/stage-M1%20in%20progress-yellow" alt="Stage" />
  <img src="https://img.shields.io/badge/business-home%20care-important" alt="Business" />
  <br>
  <img src="https://img.shields.io/badge/Spring%20Boot-4.0.10-brightgreen?logo=springboot&logoColor=white" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/JDK-25%20LTS-orange?logo=openjdk&logoColor=white" alt="JDK" />
  <img src="https://img.shields.io/badge/uni--app-Vue3-2B9939" alt="uni-app" />
  <img src="https://img.shields.io/badge/Vue-3.5-42b883?logo=vue.js&logoColor=white" alt="Vue" />
  <img src="https://img.shields.io/badge/TypeScript-5.9-3178C6?logo=typescript&logoColor=white" alt="TypeScript" />
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white" alt="MySQL" />
</p>

<p align="center"><a href="README.md">简体中文</a> · <b>English</b></p>

<p align="center"><sub>The demos are static mock data and do not call a real backend. Entry code <code>itxinfei</code> (identical on Cloudflare and GitHub Pages); demo account <code>admin / 123456</code> is prefilled — just click login on each portal. A full backend deployment follows "Local run". GitHub Pages is the backup mirror.</sub></p>

</div>

---

## Contents

- [1. Introduction](#1-introduction)　·　[2. Interface preview](#2-interface-preview)　·　[3. System architecture](#3-system-architecture)　·　[4. Order main flow](#4-order-main-flow)　·　[5. Current progress](#5-current-progress)
- [6. Frontends & engineering](#6-frontends--engineering)　·　[7. Tech stack](#7-tech-stack)　·　[8. Repository layout](#8-repository-layout)　·　[9. Local run](#9-local-run)
- [10. API & data conventions](#10-api--data-conventions)　·　[11. Engineering conventions](#11-engineering-conventions)　·　[12. Brand assets](#12-brand-assets)　·　[13. Known limits](#13-known-limits)
- [14. Open-source boundary](#14-open-source-boundary)　·　[15. License & acknowledgements](#15-license--acknowledgements)

## 1. Introduction

What ITXINFEI Homecare does in one sentence: let people book a reliable therapist at home.

The customer opens WeChat, picks a therapist by location and books a time; the therapist checks in on site at each milestone — arrival, start, finish; the merchant recruits and vets therapists, dispatches orders and reconciles accounts. Every action lands on the same order, from booking to revenue split, with no second process running alongside.

| Role | What they do |
|---|---|
| Customer | Choose therapist, book, track fulfilment, pay, review, after-sales |
| Therapist | Accept orders, serve on site, check in at milestones, view earnings (own app from M2) |
| Merchant | Recruit and vet therapists, dispatch and reassign, manage orders, reconcile |

This is not a demo project. The code runs, but it is not yet production-ready: payment is still Mock and the therapist app has not been split out. Exactly where is written more honestly in "13. Known limits" below.

A note on how it is built. The requirement contract is finalised first, then an AI toolchain writes code against it. It saves effort but the hardest part is not writing pages — it is drawing boundaries: what goes into this repository and what must stay local, enforced item by item through `.gitignore` and pre-commit self-checks.

The model benchmarks the Dongjiao-daojia pattern. We cannot match their order volume short term, but the engineering discipline is not being skipped: every order state transition is logged, money is stored only in cents, and phone numbers never appear in logs. These three things look dull but are exactly what saves you when something goes wrong.

### Pain points & solutions

| What you care about | How this solves it |
|---|---|
| Customer, therapist and merchant run three separate flows that never reconcile | All three actions land on one order; booking to split follows a single chain |
| On-site fulfilment has no evidence, disputes are hard to settle | Arrival/start/finish check-ins at milestones; every state transition is logged |
| Floating-point money causes split mismatches | Amounts stored only in cents, no decimal precision issues |
| Logs print phone numbers, privacy risk | No phone numbers in logs; customer PII is masked |
| Dispatch relies on human watching, therapist location unknown | Redis GEO location-based dispatch; Redisson distributed lock prevents duplicate acceptance |

## 2. Interface preview

The eight images come from local static prototypes (`docs/prototypes/`, internal material not published in the open-source edition), exported as public previews under [`assets/screenshots`](assets/screenshots). Names, phone numbers, addresses and order numbers are masked placeholders and do not correspond to real users.

**Customer side (mini program / H5)**

<table>
<tr>
<td align="center" width="25%"><img src="assets/screenshots/c-home.png" width="220" /><br /><sub>Home · service categories and recommended items</sub></td>
<td align="center" width="25%"><img src="assets/screenshots/c-therapist-detail.png" width="220" /><br /><sub>Therapist detail · certification and reviews</sub></td>
<td align="center" width="25%"><img src="assets/screenshots/c-booking.png" width="220" /><br /><sub>Confirm order · contact info and booking time</sub></td>
<td align="center" width="25%"><img src="assets/screenshots/c-order-list.png" width="220" /><br /><sub>My orders · fulfilment progress and payment status</sub></td>
</tr>
</table>

**Therapist side (standalone app, enabled in M2; M1 fulfilment milestones are operated by the merchant console)**

<table>
<tr>
<td align="center" width="50%"><img src="assets/screenshots/t-grab.png" width="220" /><br /><sub>Grab pool · order distance and estimated payout</sub></td>
<td align="center" width="50%"><img src="assets/screenshots/t-earnings.png" width="220" /><br /><sub>Earnings · tiered commission and today's flow</sub></td>
</tr>
</table>

**Merchant console & operations admin (PC)**

<table>
<tr>
<td align="center" width="50%"><img src="assets/screenshots/m-dashboard.png" width="420" /><br /><sub>Merchant dashboard · metrics and order flow</sub></td>
<td align="center" width="50%"><img src="assets/screenshots/o-dispatch.png" width="420" /><br /><sub>Operations console · P0 alert duty and ticket queue</sub></td>
</tr>
</table>

## 3. System architecture

<img src="assets/diagrams/architecture.png" width="100%" alt="System architecture" />

Read top to bottom: four frontends enter, one deployment unit receives them, a thin shared technical layer sits underneath, and five middleware components hang below.

- **Four frontends**: customer mini program/H5, therapist app, merchant and operations PC consoles, sharing the `/api/v1/{end}` prefix with unified Sa-Token authentication.
- **Single deployment unit**: phase one has one backend service split by business domain; Spring Modulith validates module boundaries in unit tests, and cross-module calls may only reach the other module's `api` package.
- **Thin component wrapper**: `itxinfei-onsite-starter` wraps ORM, cache, messaging, storage, scheduling and API docs into one layer; business modules do not touch third-party details directly.
- **Infrastructure**: MySQL, Redis, RocketMQ, MinIO and XXL-Job are started with `deploy/docker-compose.dev.yml`, ports chosen to avoid common local occupancy.

The diagram shows the real current state, not a plan: auth and user modules are attached, merchant is being written, and order/therapist/finance/content follow by week. Gateway, registry and microservice split are deliberately not drawn because none are done before M4.

## 4. Order main flow

<img src="assets/diagrams/order-flow.png" width="100%" alt="Order main flow" />

Eight nodes take an order from choosing a therapist to review: locate & choose → fee estimate → order & pay → merchant dispatch → on-site fulfilment → complete service → settlement & split → review & after-sales. Three places are easiest to get wrong:

- **The state machine decides**: every transition writes a history row; illegal transitions are rejected directly with no implicit jump, so an order never gets stuck halfway.
- **M1 only runs the flow**: payment is Mock, therapist operations are performed by the merchant console; first get the documents flowing, money comes later.
- **Money lands in M2**: real payment, split and settlement integrate with WeChat Pay Merchant Transfer; the platform does not build its own wallet or withdrawals.

## 5. Current progress

Design and prototyping (M0) are finished; the minimum closed loop (M1) is under construction.

| Phase | Name | Status | Goal |
|---|---|---|---|
| **M0** | Design & prototyping | Done | Tech stack finalised, prototypes and visual tokens, database baseline, API contracts |
| **M1** | Minimum closed loop | In progress | Customer order-fulfilment loop + merchant order acceptance/dispatch + backend business modules; payment via Mock |
| **M2** | Fulfilment & money | Not started | Standalone therapist app, real WeChat Pay and split, refunds, full operations console |
| **M3** | Growth & content | Not started | Coupons, flash sales, discovery feed, IM |
| **M4** | Scale | Not started | Multi-instance deployment, performance and observability |

At code level: the backend starts; the auth (`itxinfei-onsite-auth`) and user (`itxinfei-onsite-user`) modules are attached, the merchant module is being written; the four frontend projects are initialised with pinned dependencies and committed lockfiles. Icons, TabBar and launch screens for all four ends have been replaced with the project's own brand assets — none of the template defaults remain.

## 6. Frontends & engineering

| End | Form | Project directory | Tech stack | Status |
|---|---|---|---|---|
| Customer | WeChat mini program / H5 | `frontend/itxinfei-onsite-user` | uni-app + Vue 3 + TS + wot-ui | Scaffold ready, business pages in progress |
| Therapist | Standalone app | `frontend/itxinfei-onsite-therapist` | uni-app + Vue 3 + TS + wot-ui | Built, enabled in M2; M1 fulfilment operated by merchant console |
| Merchant | PC console | `frontend/itxinfei-onsite-merchant` | Vue 3 + Element Plus | Login and skeleton ready; orders/therapists/finance in progress |
| Operations | PC console | `frontend/itxinfei-onsite-admin` | Vue 3 + Element Plus | Built; standalone operations console delivered with M2 |
| Server | Modular monolith | `itxinfei-onsite-server` | Spring Boot 4.0.10 + Spring Modulith | Starts; business modules attached one by one |

Phase one has only the single `itxinfei-onsite-server` deployment unit, split by business domain with boundaries enforced by Spring Modulith. Split only when truly needed — splitting now only adds operations work.

The therapist app is built but unused: all M1 fulfilment nodes are clicked in the merchant console. It is built early because M2 starts with it and the placeholder is not waste; running it for real in M1 would add another channel to maintain.

## 7. Tech stack

> The versions in the table are locked at this moment, sourced from `itxinfei-onsite-server/pom.xml` and each project's `package.json`. If the two disagree, the files win.

| Layer | Selection | Version |
|---|---|---|
| JDK | Eclipse Temurin (LTS, `maven-enforcer` locks `[25,26)`) | 25 |
| Core framework | Spring Boot | 4.0.10 |
| Module governance | Spring Modulith (module boundary checks in unit tests) | 2.1.2 |
| Auth | Sa-Token (Boot 4 starter + Jackson 3 plugin) | 1.46.0 |
| ORM | MyBatis-Plus (`mybatis-plus-spring-boot4-starter`) | 3.5.18.1 |
| Object mapping | MapStruct / Lombok | 1.6.3 / 1.18.48 |
| API docs | springdoc (native swagger-ui) | 3.2.0 |
| Database | MySQL (utf8mb4 / InnoDB) + Flyway migrations | 8.0 |
| Cache & locks | Redis + Redisson (GEO dispatch, distributed lock, rate limit) | 7.x / 4.8.0 |
| Message queue | RocketMQ (transactional / scheduled messages) | 5.3.1 |
| Job scheduling | XXL-Job (timeout, reconciliation fallback scans) | 2.4.1 |
| Object storage | MinIO (S3 protocol, frontend presigned direct upload) | — |
| Serialization | Jackson 3 (Boot 4 default) | — |
| Mobile | uni-app classic + Vue 3 + TS strict + Vite + unibest + wot-ui + Pinia | scaffold 4.4.1 / UI 2.4.0 / Vite 5.2.8 / TS 5.8.3 |
| PC | Vue 3 + Vite + Element Plus + Pinia + vue-router | 3.5.46 / 8.4.1 / 2.14.9 / TS 6.0.3 |
| Deployment | Docker Compose monolith topology; images built with Jib | — |

The mobile request layer is self-wrapped with `uni.request` (`src/utils/request.ts` is the only instance); no second request library is introduced. The PC side uses a single `axios` instance. Dependencies are deliberately not stacked: phase one does not introduce Nacos, Gateway, Seata, Sentinel, ShardingSphere or Elasticsearch; add them only when truly needed.

## Key numbers

The figures below come from the version locks in the table and `pom.xml` / `package.json`; they are engineering structure and version statistics, not load-test results:

- **3 ends**: customer (uni-app), therapist (split in M2), merchant console (Vue 3)
- **16** technology components locked in the version table, covering JDK, framework, auth, ORM, DB, cache, MQ, scheduling, object storage and more
- **Spring Boot 4.0.10 / JDK 25 LTS**, Maven enforcer locks `[25,26)`
- **7 middleware deliberately excluded in phase one** (Nacos / Gateway / Seata / Sentinel / ShardingSphere / Elasticsearch etc.)

## 8. Repository layout

```text
itxinfei-onsite/
├── frontend/                       # four frontend projects
│   ├── itxinfei-onsite-user/                  #   customer uni-app (H5 / WeChat mini program)
│   ├── itxinfei-onsite-therapist/             #   therapist uni-app (enabled M2)
│   ├── itxinfei-onsite-merchant/              #   merchant PC console
│   └── itxinfei-onsite-admin/                 #   operations PC console
├── itxinfei-onsite-server/                    # backend · phase-one modular monolith (single deployment unit)
│   ├── itxinfei-onsite-bootstrap/             #   sole startup module: entry class + global config + Flyway scripts
│   │   └── src/main/resources/
│   │       ├── application.yml / application-dev.yml / logback-spring.xml
│   │       └── db/
│   │           ├── migration/      #     Flyway versioned migrations (full baseline + base seed)
│   │           └── seed-dev/       #     repeatable dev data (not in production)
│   ├── itxinfei-onsite-common/                #   unified response, error codes, exceptions, traceId, pagination
│   ├── itxinfei-onsite-starter/               #   thin tech wrapper (MyBatis-Plus / Redisson / Sa-Token / springdoc)
│   └── itxinfei-onsite-modules/               #   business module aggregation (auth/user attached; rest by week)
├── deploy/                         # dev orchestration: docker-compose.dev.yml + mysql/ + rocketmq/
├── assets/                         # README images: architecture, order flow, preview screenshots and generation scripts
│   ├── diagrams/                   #   architecture and order-flow diagrams (SVG + PNG + scripts)
│   └── screenshots/                #   four-end core page previews (PNG) and shoot.mjs export script
├── docs/logo/README配图/          # brand display images (27 items, published with the repo; other docs excluded)
└── .gitignore                      # the single enforcement point for the open-source release boundary
```

## 9. Local run

### Requirements

| Dependency | Version | Notes |
|---|---|---|
| JDK | Temurin 25.x | `JAVA_HOME` points to JDK 25; `maven-enforcer` blocks older versions |
| Maven | 3.9+ | No wrapper in the repo; install locally |
| Node.js | 24.16.0 | Unified across the repo; each end's `.nvmrc` locks it and `engines` aligns |
| pnpm | 12.x | uni-app ends pin `packageManager` to `pnpm@12.23.0`; PC ends use npm |
| Docker | Desktop / Engine | Start MySQL, Redis, RocketMQ, XXL-Job, MinIO |

Windows, macOS and Linux all work; commands below are written for PowerShell, with bash equivalents.

### 1. Start middleware

```powershell
cd deploy
Copy-Item .env.example .env      # change default passwords before starting
# Add a MinIO image tag: compose strongly validates MINIO_TAG, which .env.example does not preset
# MINIO_TAG=RELEASE.2025-xx-xxTxx-xx-xxZ
docker compose -f docker-compose.dev.yml up -d
docker compose -f docker-compose.dev.yml ps
```

A few pitfalls up front:

- MySQL first start runs `deploy/mysql/init.sql`, creating the `itxinfei-onsite` database and app account `itxinfei-onsite_app` (password `itxinfei-onsite_app_dev_2026`, dev only — do not copy to production).
- Before first XXL-Job start, import the official 2.4.1 `tables_xxl_job.sql` into the `xxl_job` database, otherwise the scheduler console complains "table does not exist" as soon as it starts.
- MinIO ports are deliberately set to `9100` (API) / `9101` (console) to make way for unibest H5's default 9000.
- For auth and user API integration only, MySQL + Redis are enough; RocketMQ and XXL-Job serve timeout cancellation, settlement and similar jobs.

### 2. Start the backend

```powershell
cd itxinfei-onsite-server
$env:SPRING_PROFILES_ACTIVE = "dev"
$env:DB_PASS = "itxinfei-onsite_app_dev_2026"                      # matches itxinfei-onsite_app password in deploy/mysql/init.sql
$env:REDIS_PASS = "<REDIS_PASSWORD in deploy/.env>"   # dev Redis also has a password; missing it fails to connect
mvn -DskipTests package
java -jar itxinfei-onsite-bootstrap/target/itxinfei-onsite-bootstrap-1.0.0-SNAPSHOT.jar
```

The jar name carries a version; use the actual file under `itxinfei-onsite-bootstrap/target/`. Running `OnsiteApplication` directly in the IDE works too.

On startup Flyway migrates automatically: full baseline → base seed; the `dev` profile additionally loads repeatable data from `db/seed-dev`, which production does not activate. Connection parameters are overridden by environment variables (`DB_URL` / `DB_USER` / `DB_PASS` / `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASS`); defaults point at the shared dev middleware stack `192.168.20.88` (MySQL 3306, Redis 6379). Start a local stack and override with env vars if needed.

Two addresses are enough to verify:

- Health check `http://localhost:8080/actuator/health` should return `{"status":"UP"}`
- API docs `http://localhost:8080/swagger-ui/index.html` (`/swagger-ui.html` redirects here with 302)

### 3. Start the frontends

Mobile (fastest H5 integration):

```powershell
cd frontend/itxinfei-onsite-user
pnpm install
pnpm dev:h5        # http://localhost:9000
```

Before integration copy `env/.env.example` to `env/.env` (the real `.env` is gitignored and never committed); set `VITE_SERVER_BASEURL` to the backend (default `http://192.168.20.88:8080`); for cross-port keep `VITE_APP_PROXY_ENABLE=true` so H5 requests get an `/fg-api` prefix forwarded and stripped by the devServer proxy. `src/api/` implements business requests per the API contract (10 domains: address, order, therapist, review, security etc.); backend paths are uniformly `/api/v1/...`.

- Mini program: `pnpm dev:mp`; remember to replace the AppID with your own in WeChat DevTools — the placeholder AppID in `manifest` cannot be used.
- On first start if `src/manifest.json` / `src/pages.json` are missing, run `pnpm init-baseFiles` first — these two files are generated by script from `manifest.config.ts` / `pages.config.ts`.

PC consoles:

```powershell
cd frontend/itxinfei-onsite-merchant      # for operations console use itxinfei-onsite-admin
pnpm install
$env:VITE_API_BASE_URL = "http://127.0.0.1:8080"   # unset defaults to same-origin /api
pnpm dev                       # http://localhost:5173
```

### 4. Pre-commit self-check

```powershell
cd itxinfei-onsite-server ; mvn -DskipTests package
cd frontend/itxinfei-onsite-user ; pnpm type-check ; pnpm lint        # run for all four frontend projects
```

## 10. API & data conventions

- **Unified prefix**: `/api/v1/{user|therapist|merchant|admin}`, controllers split by end.
- **Unified response body**: `{ "code": 0, "message": "success", "data": {...}, "traceId": "..." }`, `code = 0` means success.
- **Five-segment error codes**: `10xxx` system, `20xxx` customer, `30xxx` merchant, `40xxx` operations, `90xxx` third-party integration.
- **Money**: unit is always **cents**, stored in `BIGINT`, serialized as a string in output; floating-point error never enters.
- **IDs**: `Long` primary keys and similar are serialized as strings in output so the frontend never loses precision.
- **Time**: stored and serialized in `Asia/Shanghai`, `DATETIME(6)` precision not truncated.
- **Auth**: Sa-Token, request header `Authorization: Bearer <token>`; no refresh token; absolute token validity is configured server-side.

## 11. Engineering conventions

These constraints apply to contributors and to the author alike — if `verify()` fails, the build is red.

1. **Module boundaries**: enforced by Spring Modulith; cross-module calls may only reach the other module's `api` package; `ApplicationModules.verify()` runs in unit tests (`OnsiteModulithTests`) and fails on violation.
2. **Single DDL entry**: Flyway (`classpath:db/migration`). After the full baseline, increment scripts by version; executed scripts are not modified; dev seed data goes in `db/seed-dev` and is not loaded in production.
3. **Zero hardcoded business parameters**: thresholds, time limits and caps all live in `sys_config`, read by `ConfigService`; changing a value changes the rule.
4. **Unified Redis key prefix `itxinfei-onsite:`**; logs carry traceId and PII is masked before writing — phone numbers, ID numbers and addresses never enter logs.
5. **Branches & commits**: branch as `feat/<module>-<brief>`; commit messages in Chinese `type: brief` (feat / fix / refactor / docs / test / chore / perf / ci); credentials, build artifacts and internal material are not committed.

## 12. Brand assets

One brand system applied to 166 images sounds exaggerated, but it makes sense once you do it: WeChat tabs need 16px icons, iPhone needs 13 sizes without rounded corners, Android needs five densities plus adaptive two layers, the store needs 512, launch screens need two ratios, plus dark sidebars, mini-program avatars, map markers, empty states and level badges. Miss one size and the UI shows a white block or a blurry square. None of the 166 images were hand-drawn; all are derived by script from one master — change the master and regenerate everything.

Rules are maintained in a local brand spec (not published with the open-source edition): a solid emerald circle (matching the UI primary green) with a white negative shape inside that reads two ways at once (a heart and a roof), and a dark emerald "心飞到家" wordmark to the right (brand-asset-only color; the UI dark emerald is `--color-accent-ink`). All variants derive from the same master; no second graphic system is created.

<table>
<tr>
<td align="center" width="33%"><img src="docs/logo/README配图/色卡-品牌主色.png" width="300" /><br /><sub>Circle base, main visual background, accent color</sub></td>
<td align="center" width="33%"><img src="docs/logo/README配图/色卡-字标深墨绿.png" width="300" /><br /><sub>"心飞到家" wordmark, dark text hierarchy</sub></td>
<td align="center" width="33%"><img src="docs/logo/README配图/色卡-负形白.png" width="300" /><br /><sub>Heart/roof/arc negative shape, on white</sub></td>
</tr>
</table>

> Functional colors (warning, discount, success) are only for UI states and do not enter the logo itself. Gold `#F2D27A` → `#B8860B` is reserved for badges and physical brand materials, not the logo or UI palette; the in-UI star gold uses the prototype palette `--color-star`.

**Main visual & master**

<table>
<tr>
<td align="center" colspan="3"><img src="docs/logo/README配图/品牌横幅.png" width="640" /><br /><sub>Brand banner</sub><br /><sub>Repo header, site hero, external intro pages</sub></td>
<tr>
<td align="center" width="33%"><img src="docs/logo/README配图/母版-满版方.png" width="110" /><br /><sub>Full-bleed square</sub><br /><sub>Source for iOS/store/legacy Android icons</sub></td>
<td align="center" width="33%"><img src="docs/logo/README配图/母版-薄荷盘.png" width="110" /><br /><sub>Mint disc</sub><br /><sub>Transparent base, master for all small sizes</sub></td>
<td align="center" width="33%"><img src="docs/logo/README配图/母版-白盘（深底）.png" width="110" /><br /><sub>Reverse disc</sub><br /><sub>For dark emerald, brand green and photo backgrounds</sub></td>
</tr>
</table>

**Combination marks (transparent)**

<table>
<tr>
<td align="center" width="33%"><img src="docs/logo/README配图/组合标-横版彩色.png" width="220" /><br /><sub>Color horizontal</sub><br /><sub>Light headers, admin white sidebar, site white nav</sub></td>
<td align="center" width="33%"><img src="docs/logo/README配图/组合标-横版反白（深底）.png" width="220" /><br /><sub>Reverse horizontal</sub><br /><sub>Dark emerald sidebar, site dark hero (shown on dark)</sub></td>
<td align="center" width="33%"><img src="docs/logo/README配图/组合标-PC浅色.png" width="200" /><br /><sub>PC light</sub><br /><sub>Two admin themes: light with white, deep with green</sub></td>
</tr>
</table>

**Graphic marks: 5 transparent variants by background**

<table>
<tr>
<td align="center" width="20%"><img src="docs/logo/README配图/图形标-薄荷盘白负形.png" width="84" /><br /><sub>Mint disc + white negative</sub><br /><sub>Works on light and dark</sub></td>
<td align="center" width="20%"><img src="docs/logo/README配图/图形标-白盘薄荷负形（深底）.png" width="84" /><br /><sub>White disc + mint negative</sub><br /><sub>Dark emerald, brand green, photo backgrounds</sub></td>
<td align="center" width="20%"><img src="docs/logo/README配图/图形标-薄荷负形.png" width="84" /><br /><sub>Mint negative (no disc)</sub><br /><sub>Watermark on white/cream/light-gray</sub></td>
<td align="center" width="20%"><img src="docs/logo/README配图/图形标-白负形（深底）.png" width="84" /><br /><sub>White negative (no disc)</sub><br /><sub>Dark backgrounds, map markers (shown on dark)</sub></td>
<td align="center" width="20%"><img src="docs/logo/README配图/图形标-满版方.png" width="84" /><br /><sub>Full-bleed square</sub><br /><sub>Opaque icon slots</sub></td>
</tr>
</table>

**App icons, badges and favicon**

<table>
<tr>
<td align="center" width="16%"><img src="docs/logo/README配图/图标-iOS.png" width="72" /><br /><sub>iOS 13 sizes</sub></td>
<td align="center" width="16%"><img src="docs/logo/README配图/图标-安卓.png" width="72" /><br /><sub>Android 5 densities</sub></td>
<td align="center" width="16%"><img src="docs/logo/README配图/徽标-阶梯金牌.png" width="64" /><br /><sub>Level badge</sub></td>
<td align="center" width="16%"><img src="docs/logo/README配图/小图标-16.png" width="16" /><br /><sub>16</sub><br /><sub>Tab</sub></td>
<td align="center" width="16%"><img src="docs/logo/README配图/小图标-32.png" width="32" /><br /><sub>32</sub><br /><sub>Common</sub></td>
<td align="center" width="16%"><img src="docs/logo/README配图/小图标-48.png" width="48" /><br /><sub>48</sub><br /><sub>Bookmark</sub></td>
</tr>
</table>

The badges come in three alternatives (all brand-asset colors, not UI palette): standard emerald only; tiered from gray `#9AA0A6` through emerald and dark emerald to gold; and an all-gold `#F2D27A → #B8860B` gradient for gold therapists and annual honors. The 16px size went through a dedicated "optical small size" pass — coverage is computed directly at target resolution to raise negative-shape contrast by one notch, otherwise it reads as a green blob when zoomed out.

**Physical material mockups**

<table>
<tr>
<td align="center" width="50%"><img src="docs/logo/README配图/物料-工牌示意.png" width="240" /><br /><sub>Staff badge</sub><br /><sub>QR is a schematic dot matrix; fields are placeholders</sub></td>
<td align="center" width="50%"><img src="docs/logo/README配图/物料-围裙示意.png" width="160" /><br /><sub>Therapist on-site apron</sub><br /><sub>Centered chest mark</sub></td>
</tr>
</table>

These previews are display copies exported at 2x width from [`docs/logo/README配图/`](docs/logo/README配图). Only these 27 display images are published with the repo; the master, vector sources, app icons, generation scripts and preview QA checklist remain local and are not published. Architecture and flow diagrams are in [`assets/diagrams`](assets/diagrams).

> Usage rules: safe-area clearance no less than half the circle radius; use the color version on light backgrounds and the reverse version on dark/brand-green/photo backgrounds; transparent overlays only accept true-alpha images — fake "looks transparent" approaches like `multiply`/`screen` or same-color blocks are rejected. Do not stretch, recolor, add gradient shadows, or rewrite the mark. Icons and badges have matching real vector sources; bitmaps are true PNGs, not JPEGs with a changed extension. The trademark is not yet registered; complete a search before commercial use.

## 13. Known limits

What follows is the current state, not a disclaimer.

- The M1 full chain runs on Mock: payment, SMS, real-name verification and IM are all Mock or greyed out (IM is STUB in M1). The flow works; no money moves.
- M1 has no standalone therapist app; fulfilment milestones are operated by the merchant console. The standalone app and real split arrive in M2.
- The platform does not build its own wallet, stored-value balance or withdrawal system; the money chain integrates WeChat Pay Merchant Transfer in M2.
- The four frontends are business改造 on the unibest/Vite scaffold: `src/api` implements business domains per the API contract (customer 10 domains, therapist 9); merchant and operations ends are minimal sets; each end's `src/api/foo.ts` remains a scaffold example and can be ignored.
- The repo contains only the dev environment orchestration; production topology, domains, certificates and secrets are not included.
- Mobile dependency audit has several high items from transitive dependencies of the uni-app/vite toolchain. They are not handled with a blanket `audit fix`; they are processed with upgrade batches.

## 14. Open-source boundary

This line is drawn harder than in a typical open-source project because `docs/` holds business rules, not a product manual.

- Requirement specs, API contracts, decision records and initial business data under `docs/` are internal material and are not published with the open-source edition; this boundary is fixed by the root `.gitignore` and pre-commit self-checks.
- Published content is limited to: business code, engineering config and lockfiles, Flyway schema and desensitised seed, desensitised test data, brand display images under `docs/logo/README配图/`, and architecture/flow diagrams and preview screenshots under `assets/`.
- Architecture diagrams, flow diagrams and previews only present public layering, technology, business flow and desensitised placeholder data; they do not contain API lists, table structures, real business parameters or money rules.
- Credentials only go through environment variables or a local `.env`; `.env` files are never committed; change all example passwords before use.
- Licence nature: the root [`LICENSE`](LICENSE) is AGPL-3.0 (OSI-certified open-source licence), free to use, modify and distribute including commercial use; serving the public over a network requires publishing modified source, and a commercial licence is available for closed-source use. "Open-source edition" here means the code snapshot filtered by the release whitelist; internal requirement docs and business data are not part of it.

## 15. License & acknowledgements

The root [`LICENSE`](LICENSE) uses **AGPL-3.0** (OSI-certified) with dual licensing: free under AGPL-3.0 by default, with a commercial licence for closed-source use — see [`LICENSE-COMMERCIAL.md`](LICENSE-COMMERCIAL.md).

| Item | Content |
|---|---|
| Licence nature | OSI-certified open-source licence; recognised normally by both Gitee and GitHub |
| Allowed uses | Use, copy, modify, distribute, including commercial use |
| Open-source obligation | When serving users over a network, provide the modified full source per article 13; derivative works remain AGPL-3.0 |
| Must fulfil | Keep copyright and licence notices; include the full licence text with distribution |
| Commercial licence | Closed-source use (private deployment without source disclosure, secondary-development resale, closed-source SaaS) requires a commercial licence |
| Change note | Changed from BUSL-1.1 to AGPL-3.0 on 2026-12-02; previously released versions remain under the then-current BUSL-1.1 |
| Warranty & liability | Provided "as is" without warranty; not liable for losses from use |
| Trademark | No trademark, trade name or logo use is granted |

A few notes:

- You may use it without buying a commercial licence as long as you meet the AGPL open-source obligations (provide modified source to users). Contact the author for a commercial licence when you need closed-source deployment, client delivery or resale.
- Brand display images under `docs/logo/README配图/` and architecture diagrams under `assets/diagrams/` only illustrate this repository; per the Terms, the code licence does not grant trademark or logo use. The trademark is not yet registered; complete a search before commercial use.
- The two mobile projects are initialised from the unibest (MIT) scaffold; its `LICENSE` (Copyright (c) 2025 菲鸽) and the create-vue template licences for the two PC projects are preserved as-is. Subdirectory licences cover only the scaffold original code; **this project's own code is under the root AGPL-3.0**; AGPL obligations do not change the scaffold's original MIT licence.
- Third-party dependency licences are governed by their own repositories; this project does not re-license them. Backend Spring Boot, MyBatis-Plus, Sa-Token, Redisson etc. are mainly Apache-2.0 family and are used as dependencies, unaffected by the root licence.
- The repo contains no third-party credentials; real keys are injected via environment variables; `scripts/check-secrets.sh` performs content-level scanning before release.
- Thanks to Spring, uni-app, wot-ui, Element Plus, MyBatis-Plus and Sa-Token — these open-source projects saved us years.

---

Contributing: for issues, attach the symptom and reproduction path; before a PR run [9. Local run · 4. Pre-commit self-check](#4-pre-commit-self-check), and describe which end and module you changed. The code is not pretty; direct criticism is more useful than praise.

## Contact

Technical questions, bug reports, cooperation and closed-source commercial licensing — reach me directly:

- Email: [itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ: 747011882 · QQ group: [661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- Personal homepage: [https://itxinfei.github.io](https://itxinfei.github.io) (scan to visit)
  <img src="wechat-qr.jpg" alt="ITXINFEI personal homepage QR code" width="160">
- Gitee: [gitee.com/itxinfei](https://gitee.com/itxinfei) · GitHub: [github.com/itxinfei](https://github.com/itxinfei)
