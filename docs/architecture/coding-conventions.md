# SHMS — Backend & Frontend Coding Conventions

These conventions are mandatory across every backend module and frontend app.

## 1. Backend Conventions (Java 21 / Spring Boot 3.5.x — Modular Monolith)
1. **Standard API & Page Responses**:
   - Every REST endpoint returns `ApiResponse<T>` with fields: `status`, `code` (optional message code for frontend), `message`, `data`, `timestamp`.
   - Every paginated list endpoint returns `ApiResponse<PageResponse<T>>`, where `PageResponse<T>` contains `items`, `page`, `size`, `totalElements`, `totalPages`, `first`, `last`.
2. **Message Keys (No Hardcoded Messages)**:
   - Never hard-code user-facing messages in controllers, services, or exception handlers.
   - Separate exception codes (`ErrorMessageCode` / `<Domain>ErrorMessageCode`) from frontend notification codes (`ResponseMessageCode` / `<Domain>ResponseMessageCode`) and use `FrontendMessageResponse` where structured frontend message payloads are returned.
   - Resolve via Spring `MessageSource` (`messages.properties`, `messages-<module>.properties`, and `*_vi.properties`).
3. **Common Exception Hierarchy**:
   - Extend `BaseBusinessException` with a domain `ErrorCode` (`getCode()`, `getMessageKey()`, `getHttpStatus()`).
   - Handled centrally by `GlobalExceptionHandler` in `shared/common-core`, returning `ApiResponse<Void>`.
4. **Centralized Security & Schema Isolation**:
   - Reuse `shared/common-security` (`MultiIssuerJwtDecoder`, `ShmsSecurityProperties`) instead of duplicating `SecurityConfig` in modules.
   - Keep `@Table(name = "...")` schema-agnostic inside `modules/<module>`; `app` (`ModularFlywayConfig` + `ModularSchemaMetadataContributor`) maps every entity and Flyway migration to its owning schema in `shms_db`.
   - Never add foreign keys or JPA joins across different module schemas (store `UUID` references only).
4. **English Code Comments**:
   - Write Javadoc and inline comments in clear, concise **English**.
5. **Dependency Injection & Lombok**:
   - Use constructor injection with `@RequiredArgsConstructor` and `private final` fields.
   - Use Lombok (`@Getter`, `@Setter`, `@Builder`, `@Slf4j`, `@NoArgsConstructor`, `@AllArgsConstructor`) appropriately.
6. **Use-Case-Based Service Design**:
   - Split business operations into focused Use Case classes (e.g., `CreatePatientUseCase`, `ConfirmAppointmentUseCase`), not monolithic services.
   - Provide focused utility classes per business use case when reusable logic is needed (e.g., `SlotCapacityUtils`, `QrTokenUtils`).
7. **Small, Cohesive Methods & Files**:
   - Keep each class focused on a single responsibility. Never combine unrelated business logic into one method or file.

## 2. Frontend Conventions (React / TypeScript / Vite)
1. **Internationalization (i18n)**:
   - Use `i18next` + `react-i18next` with `vi` and `en` translation files. **Never hard-code** UI labels, button text, or alert messages.
2. **Reusable Component Architecture**:
   - Put shared components (`AppHeader`, `DataTable`, `Pagination`, `NotificationModal`, `ConfirmActionModal`, `ProtectedRoute`, `LoadingState`, `EmptyState`, `StatusBadge`) in `frontend/shared-ui`.
3. **Pagination, Routing, Auth & Role Guards**:
   - Support server-side pagination, React Router route segmentation, authentication checks, and role-based route/UI guards.
4. **Notification & Confirmation Modals**:
   - Always show a **Notification Modal** for operation success or error feedback.
   - Always show a **Confirmation Modal** BEFORE any data mutation (create/update/delete/cancel/revert).
5. **Per-Use-Case Utility Modules**:
   - Organize API and helper functions by business use case (e.g., `appointmentUtils.ts`, `queueUtils.ts`, `paginationUtils.ts`, `authUtils.ts`).
6. **Visual Style (Light-Blue Vinmec-Inspired Medical UI)**:
   - Clean, calm healthcare aesthetic: white surfaces (`#FFFFFF`), soft background (`#F4F9FD`), light sky-blue primary (`#0284C7` / `#0EA5E9`), pale blue accents (`#E0F2FE`), crisp slate text (`#0F172A` / `#475569`), subtle borders (`#DBEAFE`).
7. **Fixed Header**:
   - Top navigation header must stay fixed/sticky (`fixed top-0 inset-x-0 z-50` or `sticky top-0 z-50`) while scrolling page content.
