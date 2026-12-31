# Smart Hospital Management System (SHMS)

Modular Monolith Hospital Management System (Outpatient v1) built with **Java 21 + Spring Boot 3.5.0** (`backend/`) and **React 19 + TypeScript + Vite + Tailwind CSS v4** (`frontend/`).

## Backend Structure (`backend/`)
- **`app/` (`shms-app`, port `8081`)**: Unified Modular Monolith runner composing all 14 domain modules over a single PostgreSQL database (`shms_db`) with 14 isolated module schemas.
- **`gateway/` (`shms-gateway`, port `8080`)**: WebFlux BFF Gateway handling Dual-Realm Keycloak OIDC (`shms` for patients, `shms-staff` for staff/admin), `HttpOnly` cookie sessions (`SHMS_SESSION`), CORS, and routing to `shms-app`.
- **`modules/`**: 14 isolated pure-library domain modules (`patient`, `organization`, `scheduling`, `appointment`, `reception`, `clinical`, `workflow`, `diagnostic`, `billing`, `pharmacy`, `notification`, `hr`, `cms`, `reporting`), each with its own PostgreSQL schema, Flyway history (`db/migration/<module>/`), and i18n bundle (`messages-<module>.properties`).
- **`shared/`**: 6 reusable technical libraries (`common-core`, `common-security`, `common-messaging`, `event-contracts`, `observability`, `test-support`).

## Quick Start
```powershell
Copy-Item .env.example .env
docker compose --profile core up -d postgres redis kafka keycloak

# Backend (2 JVMs: shms-app on 8081 + shms-gateway on 8080)
cd backend
.\mvnw.cmd clean test
..\scripts\development\start-backend.ps1

# Seed modular database after first boot of shms-app
Get-Content "scripts\seed\seed-modular-dev-data.sql" -Raw | docker exec -i shms-postgres psql -v ON_ERROR_STOP=1 -U postgres -d shms_db

# Frontend portals (3 apps)
cd frontend
npm install
npm run dev:patient   # http://localhost:5173 (Patients)
npm run dev:staff     # http://localhost:5174 (All 12 Staff & Admin roles)
npm run dev:queue     # http://localhost:5176 (Public Queue Display)
```

## Key Documentation
- [Coding Conventions](docs/architecture/coding-conventions.md)
- [Role Portals & Test Accounts](docs/security/role-portals-and-test-accounts.md)
- [Local Run & Troubleshooting](docs/deployment/local-run-and-troubleshooting.md)
- [QA Test Matrix](docs/testing/qa-test-matrix.md)
- [Implementation Roadmap](docs/deployment/implementation-roadmap.md)
- [Role Permission Matrix](docs/security/role-permission-matrix.md)
