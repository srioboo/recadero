# Implementation Plan: Migrate Recadero to Modern Android Architecture

**Branch**: `001-migrate-android-modern` | **Date**: 2026-03-16 | **Spec**: [spec.md](spec.md)  
**Input**: Feature specification from `specs/001-migrate-android-modern/spec.md`

---

## Summary

Recadero is a legacy Android shopping list application built on Android API 19 (2014) with Java, SQLite manual operations, and deprecated Support Library. This migration modernizes the codebase to Android API 34 (2024) with Kotlin, MVVM architecture, Room ORM, coroutines, and AndroidX. The migration happens in 6 phases over 4 weeks, enabling incremental value delivery and risk reduction.

---

## Technical Context

**Language/Version**: Kotlin 1.9.20 (primary), Java (coexistence during migration)  
**Primary Dependencies**: 
- Android Gradle Plugin 8.1.0
- Kotlin Coroutines 1.7.3
- AndroidX (appcompat, lifecycle, room, fragment)
- Material Design 3 (com.google.android.material 1.10.0)

**Storage**: Room Database 2.6.1 (SQLite abstraction, type-safe DAOs)  
**Testing**: 
- Unit: JUnit 4.13.2, Kotlin coroutine test utilities
- Instrumentation: Espresso 3.5.1, AndroidX Test runners

**Target Platform**: Android devices, API 24 (7.0) through API 34 (14), phones and tablets  
**Project Type**: Mobile app (single-module, convertible to multi-module)  
**Performance Goals**: 
- Build time: ≤120s clean, ≤30s incremental
- App startup: ≤1500ms cold, ≤500ms warm
- Memory: ≤80MB steady state, ≤120MB peak

**Constraints**: 
- No breaking changes to user data persistence (must survive database migration)
- App must run on both old (API 24) and new (API 34) emulators during testing
- Gradle sync must not block IDE for >5 seconds
- No external web services required (offline-first shopping list)

**Scale/Scope**: 
- ~15 Activities (legacy), target 4-5 with MVVM
- ~8 Fragments (legacy)
- ~50 layouts (XML)
- ~3000+ lines of Java code → ~2200 lines Kotlin (30% reduction via idioms)
- 2 primary data entities: Producto, ListaCompra

---

## Constitution Check

**GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.**

**Constitution**: Recadero Constitution v1.0.0 ([.specify/memory/constitution.md](.specify/memory/constitution.md))

**Principle Alignment Verification**:

| Principle | Plan Compliance | Status |
|-----------|-----------------|--------|
| **I. Modern Architecture First** | MVVM architecture mandatory in Phases 3-4. ViewModel + Repository + Room layers defined. | ✅ PASS |
| **II. Kotlin & Type-Safety Mandatory** | All new code (Phase 3+) in Kotlin. Room type-safe DAOs (Phase 3). No `!!` operators in final code. | ✅ PASS |
| **III. Incremental Phase-Based Migration** | 6-phase approach with gates. Phase 0-1 infrastructure, Phase 2 AndroidX, Phase 3-4 MVVM+Kotlin, Phase 5 polish. | ✅ PASS |
| **IV. Test Coverage Mandatory (NON-NEGOTIABLE)** | Phase 5: ≥80% coverage for ViewModel/Repository/DAO layers. Unit + integration tests required. | ✅ PASS |
| **V. Documentation & Examples Driven** | Plan references existing guides (GUIA_MIGRACION_ANDROID_MODERNO.md). New patterns documented in code + examples. | ✅ PASS |

**Constraints Satisfied**:
- ✅ Minimum SDK: API 24 (Android 7.0)
- ✅ Target SDK: API 34 (Android 14)
- ✅ Gradle: 8.1.0+
- ✅ Kotlin: 1.9.20+
- ✅ AndroidX: Latest stable
- ✅ No deprecated tech: AsyncTask → Coroutines, SQLiteOpenHelper → Room, findViewById → ViewBinding

**Conclusion**: Plan is **CONSTITUTION-COMPLIANT**. Proceed to Phase 0.

---

## Project Structure

### Documentation (this feature)

```
specs/001-migrate-android-modern/
├── plan.md                 # This file (implementation plan)
├── spec.md                 # Feature specification with user stories
├── research.md             # Phase 0 output (deprecated tech analysis)
├── data-model.md           # Phase 1 output (Room entities design)
├── tasks.md                # Phase 2 output (actionable task list)
├── contracts/              # API contracts (if applicable)
│   └── room-schema.sql     # Room database schema
└── README.md               # Quick reference for developers
```

### Source Code (repository root - EXISTING)

```
recadero/
├── app/
│   ├── build.gradle        # [WILL UPDATE] Phase 0: Gradle 8.1.0, dependencies
│   ├── src/
│   │   ├── main/
│   │   │   ├── AndroidManifest.xml
│   │   │   ├── java/org/sirantar/recadero/
│   │   │   │   ├── control/activity/   # Activities (legacy Java, will convert)
│   │   │   │   ├── modelo/dao/         # DAOs (legacy SQLite, will convert to Room)
│   │   │   │   └── ...
│   │   │   ├── kotlin/org/sirantar/recadero/
│   │   │   │   ├── viewmodel/          # [NEW] Phase 3: ViewModels
│   │   │   │   ├── repository/         # [NEW] Phase 3: Repositories
│   │   │   │   ├── database/           # [NEW] Phase 3: Room entities + DAOs
│   │   │   │   └── ...
│   │   │   └── res/
│   │   │       ├── layout/
│   │   │       ├── menu/
│   │   │       └── values/
│   │   └── test/
│   │       └── java/org/sirantar/recadero/
│   │           ├── viewmodel/          # [NEW] Phase 5: ViewModel unit tests
│   │           ├── repository/         # [NEW] Phase 5: Repository tests
│   │           └── database/           # [NEW] Phase 5: Room DAO tests
│   └── ...
├── build.gradle            # [WILL UPDATE] Phase 0: Plugin versions
└── settings.gradle
```

### Phase Gates & Deliverables

```
Phase 0 (2 days): Infrastructure → Gradle 8.1.0 ✅ Builds cleanly
Phase 1 (2 days): AndroidX Migration → All imports updated ✅ App compiles
Phase 2 (3 days): MVVM Infrastructure → ViewModel base + Room setup ✅ Builds + syncs
Phase 3 (5 days): Core Screens (Kotlin) → ListasCompra + Product Selection + Navigation ✅ UI works, no crashes
Phase 4 (5 days): Remaining Screens + Kotlin → All Activities converted + type-safety verified ✅ Full app functional
Phase 5 (3 days): Testing & Polish → 80%+ coverage, performance benchmarked, release ready ✅ Ready for production
```

---

## Architecture Overview

### Pre-Migration (Legacy - Current State)

```
Activity
  ├─ findViewById() → View references
  ├─ onCreate() logic mixed (UI + business logic)
  ├─ AsyncTask for background work
  └─ Direct SQLiteDatabase calls → DAO methods → SQL strings (runtime failures possible)
```

### Post-Migration (Modern - Target State)

```
Activity/Fragment
  ├─ ViewBinding → Type-safe view references (compile-time verified)
  ├─ Observe LiveData from ViewModel
  ├─ ViewModel (lifecycle-aware, survives rotation)
  │   ├─ Holds UI state in LiveData
  │   ├─ Launches coroutines (main thread safety)
  │   └─ Delegates data ops to Repository
  ├─ Repository (single source of truth)
  │   └─ Decides data source: Room (local) or API (remote)
  └─ Room Database
      ├─ Entity: ProductEntity, ListaCompraEntity
      └─ DAO: ProductDAO, ListaCompraDAO (type-safe @Query methods)
```

### Data Flow Example: Load Shopping Lists

```
User opens ListasCompraActivity
  → Activity inflates layout with ViewBinding
  → Activity creates/gets ListasCompraViewModel
  → Activity observes viewModel.listas: LiveData<List<ListaCompra>>
  → ViewModel.init() launches coroutine
    → Repository.getListas()
      → Room DAO query: SELECT * FROM lista_compra
      → Returns List<ListaCompra>
      → Emits to LiveData
  → LiveData observer notifies Activity
  → RecyclerView updates with list items
```

---

## Migration Phases (6 Total)

### Phase 0: Gradle & Core Dependency Update (2 days)

**Goal**: Build system modernization, zero compilation errors with new SDK targets.

**Key Changes**:
- Update `build.gradle` (root) to use Gradle 8.1.0 plugin syntax
- Update `app/build.gradle` with compileSdk 34, minSdk 24, Kotlin plugin
- Add core AndroidX + Kotlin + Room dependencies
- Remove all `android.support.*` libs from dependencies

**Deliverable**: App compiles with `./gradlew build` (zero errors, zero support lib references)

**Verification**:
```bash
./gradlew build
# Expected: BUILD SUCCESSFUL, no deprecated API warnings
```

---

### Phase 1: AndroidX Full Migration (2 days)

**Goal**: Replace all `android.support.*` imports with `androidx.*`.

**Key Changes**:
- Bulk find-replace: `android.support.v4.app.Fragment` → `androidx.fragment.app.Fragment`
- Bulk find-replace: `android.support.v4.widget.DrawerLayout` → `androidx.drawerlayout.widget.DrawerLayout`
- Update AndroidManifest.xml (if needed)
- Verify no import conflicts

**Deliverable**: App compiles, zero `android.support.*` imports remain, app runs on emulator (hotspot may lag but functional)

**Verification**:
```bash
grep -r "android.support" app/src/ --include="*.java" --include="*.kt"
# Expected: zero matches
./gradlew build && emulator runs app successfully
```

---

### Phase 2: MVVM Core Infrastructure (3 days)

**Goal**: Establish ViewModel + Repository + Room database layers.

**Key Changes**:
- Create base Room database class (RecaderoDatabase)
- Create ProductEntity and ListaCompraEntity (with @Entity, @PrimaryKey, @Relation annotations)
- Create ProductDAO and ListaCompraDAO with @Query, @Insert, @Update, @Delete
- Create Repository classes (ProductRepository, ListaCompraRepository)
- Create base ViewModel with lifecycle awareness

**Deliverable**: 
- Room database creates schema on first run (no migrations yet)
- DAOs can insert/query without crashes
- ViewModels bind to Activities without errors

**Verification**:
```bash
Room database opens, schema created
Insert product via DAO: success
Query products: returns correct results
ViewModel observed by Activity: LiveData emits data
```

---

### Phase 3: Modern Core Screens - Kotlin & MVVM (5 days)

**Goal**: Convert flagship screens to Kotlin + MVVM.

**Key Changes**:
- Convert `ListasCompraActivity.java` → `ListasCompraActivity.kt` (use ViewModel)
- Convert `ListasCompraFragment` to observe ListasCompraViewModel
- Implement RecyclerView adapter with ListAdapter (not legacy ArrayAdapter)
- Add coroutine-based data loading (no AsyncTask)
- Use ViewBinding for layout inflation

**Screens Converted**:
1. ListasCompraActivity (shopping list master screen)
2. ProductSelectionActivity (product selection for list)
3. ProductListFragment (product display)

**Deliverable**: 
- Users see shopping lists load without BlockingQueue/AsyncTask
- Rotation does not reload data (ViewModel state preserved)
- RecyclerView efficiently updates with animations

**Verification**:
```bash
App runs on API 34 emulator
Lists load quickly (< 2 sec)
Rotate device: no data reload, no crashes
RecyclerView updates efficiently
```

---

### Phase 4: Remaining Screens - Full Java → Kotlin (5 days)

**Goal**: Convert all remaining Activities/Fragments to Kotlin + MVVM.

**Key Changes**:
- Convert remaining Activities (settings, dialogs, etc.)
- Replace all AsyncTask with coroutines
- Migrate all DAOs to Room
- ViewBinding for all layouts
- Null-safe data handling (no `!!` operators)

**Deliverable**: 
- 100% of Activities in Kotlin
- 100% of data ops through Room DAOs
- Zero AsyncTask subclasses

**Verification**:
```bash
find app/src -name "*.java" | wc -l
# Expected: near zero (maybe 1-2 for test utilities)
./gradlew build && manual QA testing all screens functional
```

---

### Phase 5: Testing, Documentation & Polish (3 days)

**Goal**: Comprehensive testing, 80%+ code coverage, documentation finalization.

**Key Changes**:
- Unit tests for all ViewModels (LiveData emission, state updates)
- Integration tests for Repository + Room DAO
- Instrumentation tests for critical UI flows
- Update code comments and inline documentation
- Performance profiling (build time, memory, startup)

**Deliverable**: 
- ≥80% coverage for ViewModel/Repository/DAO layers
- Zero memory leaks in profiler
- Build time < 120 seconds (clean)
- Documentation in GUIA_MIGRACION_ANDROID_MODERNO.md updated

**Verification**:
```bash
./gradlew testDebugUnitTestCoverage
# Expected: ≥80%
Android Studio Profiler: heap, no memory leaks
adb shell am start-profiling app / time
# Expected: cold start ≤ 1500ms
```

---

## Known Risks & Mitigation

| Risk | Severity | Mitigation |
|------|----------|-----------|
| **Room schema migration conflicts** | HIGH | Keep Phase 2 schema simple, test migrations on test data before production |
| **Kotlin build time regression** | MEDIUM | Profile incremental builds, cache intermediate outputs, monitor during each phase |
| **Coexistence bugs (Java ↔ Kotlin)** | MEDIUM | Extensive QA on interop, test activity lifecycles with mixed code |
| **Database corruption during migration** | HIGH | Backup production data before deployment, test with real-world dataset |
| **Memory leaks in ViewModel retention** | MEDIUM | Use LeakCanary + profiler, review lifecycle observers, ensure coroutines cancelled properly |
| **UI layout inflation slowdown with ViewBinding** | LOW | ViewBinding is negligible overhead; verify with profiler if needed |

---

## Success Criteria

✅ All 6 phases completed on schedule (4 weeks)  
✅ Zero backward compatibility breaks in database schema  
✅ App runs on API 24 (7.0) and API 34 (14) without crashes  
✅ Build time ≤120 seconds (clean), ≤30 seconds (incremental)  
✅ ≥80% test coverage for MVVM layers  
✅ Memory footprint ≤80MB steady state  
✅ AppStart latency ≤1500ms cold, ≤500ms warm  
✅ Team trained on Kotlin, MVVM, Room, coroutines patterns  

---

## Governance & Review Checkpoints

| Phase | Review Gate | Owner | Sign-Off |
|-------|-------------|-------|----------|
| 0 | Builds cleanly, zero support lib imports | Tech Lead | Yes |
| 1 | All imports updated to AndroidX | Code Review | Yes |
| 2 | Room database + DAO contract verified | DB Architect | Yes |
| 3 | Core screens functional in Kotlin | QA | Yes |
| 4 | All screens converted, AsyncTask removed | Code Review | Yes |
| 5 | 80%+ coverage, performance verified, docs done | Tech Lead + QA | Go/No-Go |

