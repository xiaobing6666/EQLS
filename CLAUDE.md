# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Education quality assessment and improvement system (基于大数据的教育质量评估与改进系统). Monolithic frontend+backend app with 4 user roles: admin, teacher, student, supervisor.

## Build & Run Commands

```bash
# Backend (Spring Boot, port 8081)
cd backend
mvn clean package                    # Build JAR
java -jar target/edu-quality-system-1.0.0.jar  # Run

# Frontend (Vue 3 + Vite, port 3000)
cd frontend
npm install                          # Install deps
npm run dev                          # Dev server
npm run build                        # Production build

# Both at once (Windows)
start.bat                            # Starts backend :8081 + frontend :3000
stop.bat                             # Kills both

# Database
mysql -u root -p < sql/init.sql      # Schema + seed data
mysql -u root -p edu_quality_system < sql/patch_20260510.sql
mysql -u root -p edu_quality_system < sql/patch_20260516.sql
```

No tests exist. No linting configured. No Docker setup.

## Architecture

**Backend**: Spring Boot 2.7.18, Java 8, MyBatis-Plus 3.5.5, Spring Security + JWT

**Frontend**: Vue 3 (Composition API `<script setup>`), Vite 8, Element Plus 2.14, ECharts 6, Pinia 3

**Database**: MySQL 8, database `edu_quality_system`, 13 tables

### Key architectural points

- **Single Service class**: `EvaluationCompute` is the only `@Service`. All other business logic lives directly in Controllers calling Mappers.
- **No service layer**: Controllers inject Mappers directly for CRUD. Only evaluation computation goes through `EvaluationCompute`.
- **Annotation-based SQL only**: All custom queries use `@Select` annotations in Mapper interfaces. The `mybatis-plus.mapper-locations` config pointing to XML files is unused — no XML mapper files exist.
- **Synchronous evaluation cascade**: A single grade write triggers ~20 DB operations synchronously (warning check + student/course/teacher evaluation recomputation via `EvaluationCompute`).
- **Hardcoded semester**: `EvaluationCompute` has `private static final String SEMESTER = "2025-2026-2"` — must be changed in code for new semesters.
- **No role-based authorization at API level**: Security only checks authentication (logged in), not authorization (which role can access which endpoint). Any authenticated user can call any `/api/**` endpoint.

### Request flow

```
Frontend (Vue) → Axios → Vite proxy /api → Spring Security (JwtAuthFilter) → Controller → Mapper → MySQL
                                                      │
                                              EvaluationCompute (only for write operations that affect scores)
```

### Backend package structure (`com.edu.system`)

- `controller/` — 11 REST controllers, one per domain
- `service/EvaluationCompute` — multi-dimensional evaluation scoring algorithm + warning triggers
- `mapper/` — 12 MyBatis-Plus mapper interfaces with `@Select` custom queries
- `entity/` — 11 `@Data` entity classes mapping to DB tables
- `config/` — `SecurityConfig` (JWT filter chain, stateless sessions, BCrypt) + `CorsConfig` (allow all)
- `filter/JwtAuthFilter` — extracts Bearer token, sets SecurityContext with `ROLE_{role}`
- `utils/` — `JwtUtil` (HS512 token ops) + `R<T>` (unified response wrapper: `{code, msg, data}`)

### Frontend structure (`frontend/src`)

- `api/request.js` — Axios instance with JWT interceptor; auto-redirects on 401/403
- `api/index.js` — all API call definitions grouped by domain
- `router/index.js` — 4 route groups (admin/teacher/student/supervisor) + navigation guard
- `stores/user.js` — Pinia store persisting auth state to localStorage
- `layout/Layout.vue` — shared sidebar+header, menu items vary by role
- `views/{admin,teacher,student,supervisor}/` — role-specific pages

### Core business flows

1. **Grade save** → compute total (usual×0.4 + exam×0.6) → create/resolve grade warning → recompute student + course + teacher evaluations
2. **Attendance save** → check attendance rate → create/resolve attendance warning if rate < 70%
3. **Questionnaire submit** → create questionnaire if needed → insert answer → recompute course + teacher evaluations
4. **Evaluation compute** → fetch raw data (grades, attendance, questionnaires) → calculate 6 weighted dimensions → upsert to `edu_evaluation_score` → trigger comprehensive warning if score < 70

### Database notes

- `edu_course_class` table exists in schema but has no Entity, no Mapper, and is unused in code
- All passwords are BCrypt-hashed; default password is `123456`
- Logical delete field `deleted` is configured but not consistently used across entities
