# Recadero Constitution
<!-- Android Shopping List Migration Project -->

## Core Principles

### I. Modern Architecture First
Every component MUST follow MVVM architecture pattern with clear separation of concerns.
Enforced constraints:
- **ViewModel** layer: UI state management, lifecycle-aware
- **Repository** layer: Single source of truth for data
- **Database layer**: Room ORM (type-safe, nullable-safe)
Rationale: Modern architecture enables testing, maintainability, and aligns with Android best practices (2023+).

### II. Kotlin & Type-Safety Mandatory
All NEW code MUST be Kotlin with enforced compile-time type safety. No `!!` operators (non-null assertions) in production code. All nullability MUST be explicit in types.
Required patterns:
- Kotlin coroutines for async operations (NO AsyncTask)
- Room Database for persistence (NO raw SQLite)
- LiveData/StateFlow for reactive UI updates
- ViewBinding (NO findViewById)
Rationale: Kotlin eliminates entire classes of bugs (NullPointerException, type mismatches). Room provides type-safe queries. Eliminates 10+ years of technical debt.

### III. Incremental Phase-Based Migration
Migration happens in 6 documented phases with clear Phase Gates. Each phase MUST be:
1. Fully documented in GUIA_MIGRACION_ANDROID_MODERNO.md
2. Tested with integration tests before proceeding
3. Recorded in PLAN_EJECUCION_PASO_A_PASO.md with exact commands
4. Verified against PLAN_EJECUCION_PASO_A_PASO.md milestone checklist
Rationale: Prevents scope creep, enables rollback, keeps team aligned on progress, legacy code coexists with modern code safely during migration.

### IV. Test Coverage Mandatory (NON-NEGOTIABLE)
Every feature and every refactored component MUST have:
- **Unit tests** (ViewModel tests, Repository tests, util function tests)
- **Integration tests** (Room DAO tests, API integration tests)
- **UI tests** (critical user workflows only)
Test coverage MUST be ≥80% for all production code in modern architecture layers. Tests MUST run green before any PR merge.
Rationale: Migration introduces risk; comprehensive testing catches regressions early and builds confidence in refactored code.

### V. Documentation & Examples Driven
Every new pattern MUST be documented with working code examples. Configuration clarity required.
Mandatory artifacts:
- Code examples in EJEMPLOS_KOTLIN_MIGRACION.kt, EJEMPLOS_ROOM_DATABASE.kt, EJEMPLOS_VIEWMODEL.kt
- Inline code comments explaining WHY (not just WHAT)
- FAQ_Y_TROUBLESHOOTING.md updated whenever a new issue is encountered
- Migration guides updated when a new pattern emerges
Rationale: Documentation becomes institutional knowledge. Future contributors (or self, 6 months later) can understand patterns and apply them consistently.

## Technology Stack Requirements

The Recadero project MUST target:
- **Minimum SDK**: API 24 (Android 7.0, 2016)
- **Target SDK**: API 34 (Android 14, 2023)
- **Gradle**: 8.1.0 or higher
- **Kotlin**: 1.9.20 or higher
- **AndroidX**: Latest stable (no android.support.* imports)
- **Build System**: Gradle with module-based architecture (where feasible)

Deprecated technologies MUST NOT be introduced:
- NO android.support.* imports (use androidx.*)
- NO AsyncTask (use Coroutines)
- NO SQLiteOpenHelper (use Room)
- NO findViewById (use ViewBinding)
- NO raw SQL queries (use Room DAO/Query)

## Development Workflow & Quality Gates

### Code Review Process
1. All PRs MUST reference a milestone or issue from PLAN_EJECUCION_PASO_A_PASO.md
2. Code MUST pass lint checks (Kotlin linter + custom Android checks)
3. All new code MUST include tests passing with ≥80% coverage
4. Migrations MUST include backward compatibility layer (if replacing legacy code)
5. Documentation example files MUST be kept in sync with actual implementation

### Merge Criteria
- ✅ Tests green (unit + integration)
- ✅ Lint/static analysis clean
- ✅ Documentation updated (code+examples or FAQ)
- ✅ Milestone progress tracked in PLAN_EJECUCION_PASO_A_PASO.md

### Scope Limitations
- NO scope sprawl: Stay within the 6 migration phases
- NO new architectural patterns without Constitution amendment
- NO experimental frameworks (stick to Android Jetpack ecosystem)

## Governance

This Constitution supersedes all ad-hoc practices and is the source of truth for Recadero architecture and migration governance.

**Amendment Process**: Amendments require:
1. Written proposal documenting the change
2. Rationale: why the current principle is insufficient
3. Migration plan: how existing code adheres to new principle
4. Approval by primary maintainer
5. Version bump following semantic versioning rules
6. Sync check: dependent templates (templates/*.md) updated

**Compliance Verification**: 
- All PRs/reviews verify constitution compliance
- Quarterly audits against PLAN_EJECUCION_PASO_A_PASO.md
- Non-compliance MUST be escalated with remediation plan

**Runtime Guidance**: For day-to-day development decisions not covered by principles, refer to:
- GUIA_MIGRACION_ANDROID_MODERNO.md (pattern details)
- PLAN_EJECUCION_PASO_A_PASO.md (execution steps)
- FAQ_Y_TROUBLESHOOTING.md (common issues + solutions)

**Version**: 1.0.0 | **Ratified**: 2026-01-24 | **Last Amended**: 2026-03-16
