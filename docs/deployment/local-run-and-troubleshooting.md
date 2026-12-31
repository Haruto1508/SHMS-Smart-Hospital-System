# SHMS — Local Development Run Guide & Troubleshooting

## 1. Prerequisites
- **Java 21 LTS** (verified: `21.0.12.1`)
- **Node.js 24+ / npm 11+** (verified: `Node v24.21.0`, `npm 11.19.0`)
- **Docker Desktop** (verified: `29.7.2`)
- **Maven Wrapper** included (`backend/mvnw.cmd`, Maven `3.9.9`) — no separate Maven install required

## 2. Architecture & Port Map (Modular Monolith)
| Component | Path | Port | Database / Schema |
|---|---|---|---|
| `shms-gateway` (WebFlux BFF) | `backend/gateway/` | `8080` | None (stateless cookie session) |
| `shms-app` (14 domain modules) | `backend/app/` | `8081` | `shms_db` (14 isolated schemas) |
| 14 Domain Modules (pure library JARs) | `backend/modules/<module>/` | Inside `shms-app` | `shms_db.<module>` (`patient`, `organization`, `scheduling`, `appointment`, `reception`, `clinical`, `workflow`, `diagnostic`, `billing`, `pharmacy`, `notification`, `hr`, `cms`, `reporting`) |
| `patient-portal` | `frontend/patient-portal/` | `5173` | — |
| `staff-portal` (12 role nội bộ & quản trị) | `frontend/staff-portal/` | `5174` | — |
| `queue-display` | `frontend/queue-display/` | `5176` | — |
| PostgreSQL / Redis / Kafka / Keycloak | Docker `core` profile | `5432` / `6379` / `9092` / `8180` | `shms_db`, `keycloak_db` |

*(Optional monitoring profile adds Prometheus `9090` / Grafana `3000`.)*

## 3. Running Locally (~12GB RAM Friendly)

### Step 1: Start Infrastructure (Docker)
```powershell
Copy-Item .env.example .env
docker compose --profile core up -d postgres redis kafka keycloak
```
*(Note: `minio/minio:latest` currently fails to pull from Docker Hub — replace image before testing diagnostic file uploads.)*

### Step 2: Run Backend (Only 2 JVMs)
- **Option A — IntelliJ IDEA (recommended)**:
  1. Open `backend/pom.xml` as Project (JDK 21, Enable annotation processing).
  2. Click **Reload All Maven Projects**.
  3. Open **Services (`Alt + 8`)** and start:
     - `ShmsModularApplication` (`8081`, VM options: `-Xms256m -Xmx512m`)
     - `ApiGatewayApplication` (`8080`, VM options: `-Xms192m -Xmx384m`)
- **Option B — PowerShell Script**:
  ```powershell
  .\scripts\development\start-backend.ps1
  ```
- **Option C — Verify Build & Tests**:
  ```powershell
  cd backend
  .\mvnw.cmd clean test
  ```

### Step 3: Seed Sample Data (after first boot of `shms-app`)
`ModularFlywayConfig` creates and migrates all 14 schemas in `shms_db` automatically on startup. Then seed demo records:
```powershell
Get-Content "scripts\seed\seed-modular-dev-data.sql" -Raw | docker exec -i shms-postgres psql -v ON_ERROR_STOP=1 -U postgres -d shms_db
```

### Step 4: Run Frontend Portals
```powershell
cd frontend
npm install
npm run dev:patient   # http://localhost:5173
npm run dev:staff     # http://localhost:5174 (all 12 internal staff & admin roles)
npm run dev:queue     # http://localhost:5176
```

## 4. Common Troubleshooting
- **Port `8080` or `8081` already in use**: stop existing Java processes before starting in IntelliJ.
- **Staff login (`shms-staff`) realm missing**: import `infrastructure/keycloak/realm-shms-staff.json` in Keycloak Admin Console (`http://localhost:8180`) via **Create Realm** (or **Partial import** with `Overwrite`).
- **Database connection refused**: check `docker compose ps` and verify `SHMS_DB_PASSWORD` in `.env` matches PostgreSQL.
- **CORS error from Vite**: verify `CORS_ALLOWED_ORIGINS` in `.env` contains `http://localhost:5173`, `http://localhost:5174`, `http://localhost:5176`.
- **Deleted Keycloak user still appears logged in**: `shms-gateway` verifies the realm UserInfo endpoint on `/api/v1/auth/me` and invalidates the `SHMS_SESSION` cookie immediately on `401`/`403`.
