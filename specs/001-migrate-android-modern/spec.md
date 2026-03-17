# Feature Specification: Migrate Recadero to Modern Android Architecture

**Feature Branch**: `001-migrate-android-modern`  
**Created**: 2026-03-16  
**Status**: Draft  
**Input**: Android migration project from API 19 (2014) to API 34 (2024) with Kotlin + MVVM + Room

---

## User Scenarios & Testing *(mandatory)*

### User Story 1 - App Launches Successfully on Modern Android (Priority: P1)

The app must run on modern Android versions (API 24+) without crashes, demonstrating complete build system modernization and dependency migration.

**Why this priority**: This is the foundational MVP checkpoint. If the app crashes on startup, no other stories matter. This validates the entire Gradle update, SDK compatibility, and AndroidX migration.

**Independent Test**: Double-click app icon on Pixel device (API 34). App launches, shows main screen, no errors in logcat.

**Acceptance Scenarios**:

1. **Given** app is built with Gradle 8.1 and compileSdk 34, **When** user launches app on Android 14 device (API 34), **Then** app starts without crashes or exceptions
2. **Given** app has migrated all imports from `android.support.v4.*` to `androidx.*`, **When** app runs, **Then** no import-related ClassNotFoundException or method errors occur
3. **Given** app targets minSdk 24 (Android 7.0), **When** user runs on Android 7.0 device, **Then** app starts without runtime errors

**Acceptance Criteria**:
- App builds with zero compilation errors
- App runs with zero runtime crashes on first launch
- No deprecation warnings for critical AndroidX components in logcat

---

### User Story 2 - Shopping Lists and Products Display in MVVM with LiveData (Priority: P1)

Replace legacy AsyncTask-based data loading with Kotlin coroutines + ViewModel + LiveData reactive pattern. Users see shopping lists and products load reactively with proper lifecycle handling.

**Why this priority**: Demonstrates the core MVVM architecture replacement. Validates that reactive data binding works, that ViewModels preserve state across rotations, and that data survives lifecycle transitions properly.

**Independent Test**: Launch app → View shopping lists screen → Rotate device → Lists remain visible with correct data. Verify no memory leaks or redundant data loads in profiler.

**Acceptance Scenarios**:

1. **Given** a ViewModel manages shopping list state with LiveData, **When** user opens shopping lists screen, **Then** LiveData emits list data and UI updates reactively
2. **Given** user rotates device while viewing shopping list, **When** screen rotates, **Then** ViewModel persists state and UI restores without reloading data
3. **Given** async data load is delegated to ViewModel coroutines, **When** data arrives, **Then** LiveData notifies observers and UI thread safety is guaranteed

**Acceptance Criteria**:
- Shopping lists load via ViewModel, not Activity/Fragment directly
- LiveData emission triggers UI updates on main thread
- Device rotation does NOT cause extra network/database queries
- No NullPointerException from null observations

---

### User Story 3 - Room Database Replaces SQLite Manual Queries (Priority: P1)

Migrate from raw SQLite CRUD operations to type-safe Room DAO queries. Products and shopping lists persist correctly, with full transactional integrity.

**Why this priority**: Reduces bug surface area immensely. Type-safe queries eliminate SQL injection and typo-related crashes. This is core to the modern architecture shift.

**Independent Test**: Create a shopping list → Add products → Kill app process → Relaunch → Data persists exactly. Verify Room migration runs automatically on first install.

**Acceptance Scenarios**:

1. **Given** Room entities are defined (ProductEntity, ListaCompraEntity), **When** user creates a product, **Then** product is stored via Room DAO without raw SQL
2. **Given** user closes product list, **When** app reopens, **Then** all products are retrieved from Room database intact
3. **Given** Room database schema is version 1, **When** database opens, **Then** Room executes schema creation transactions with no errors

**Acceptance Criteria**:
- All CRUD operations use Room DAO, not SQLiteDatabase or cursor objects
- Type-safe queries (no string-based SQL in production code)
- Entities use `@Entity`, `@PrimaryKey`, `@Relation` annotations
- DAOs use `@Query`, `@Insert`, `@Update`, `@Delete` annotations
- Database operations run on background threads (suspend functions or coroutines)

---

### User Story 4 - ViewBinding Replaces findViewById (Priority: P2)

Eliminate all `findViewById()` calls. Use generated ViewBinding classes for type-safe, null-safe view references.

**Why this priority**: Improves runtime safety and IDE support. Enables compile-time view verification. P2 because it's refactoring legacy patterns, not new functionality.

**Independent Test**: Open any Activity/Fragment → No `findViewById()` visible in code → All view references use `binding.viewName`. Compile-time verification confirms all views exist.

**Acceptance Scenarios**:

1. **Given** ViewBinding is enabled in build.gradle, **When** Activity/Fragment inflates layout, **Then** binding object provides type-safe access to all views
2. **Given** a view exists in XML layout, **When** Activity references it via binding, **Then** reference is null-safe and compile-time verified
3. **Given** view is renamed in layout, **When** code compiles, **Then** compilation fails immediately with clear error

**Acceptance Criteria**:
- Zero `findViewById()` calls in Activities/Fragments
- All views referenced via auto-generated binding classes
- Layout XML naming follows camelCase convention (`android:id="@+id/productListRecycler"`)

---

### User Story 5 - Navigation and Fragments Use FragmentContainerView (Priority: P2)

Replace legacy `FragmentTransaction` boilerplate with modern Navigation component patterns. Fragments transition smoothly with proper backstack handling.

**Why this priority**: Improves navigation reliability and reduces boilerplate. P2 because navigation logic is secondary to MVVM/Room, but essential for UX polish.

**Independent Test**: Navigate between shopping lists → Product selection → Back button returns correctly → Backstack no longer contains destroyed fragments.

**Acceptance Scenarios**:

1. **Given** Navigation component is configured, **When** user navigates between screens, **Then** fragment transitions include proper animations and backstack entries
2. **Given** user presses back button, **When** backstack is not empty, **Then** previous fragment is restored with correct state
3. **Given** fragment is replaced during navigation, **When** old fragment is destroyed, **Then** ViewModel is cleaned up and no memory leaks occur

**Acceptance Criteria**:
- Navigation Drawer uses `NavController` (not manual FragmentTransaction)
- Fragments use `FragmentContainerView` in layouts (not `FrameLayout` + `ft.replace()`)
- Back navigation works correctly without manual stack management

---

### User Story 6 - Kotlin Extension Functions and Coroutines Adopted (Priority: P2)

Leverage Kotlin idioms: extension functions, data classes, coroutine builders (`launch`, `withContext`). Reduce Java boilerplate by 30%.

**Why this priority**: Code quality and maintainability improvement. P2 because it's refactoring technique, not new capability. But important for long-term team productivity.

**Independent Test**: Scan codebase → Find extension functions like `ViewPager.setupAdapter()` → Find data classes without getter/setter boilerplate → Find coroutines instead of callbacks.

**Acceptance Scenarios**:

1. **Given** data class is defined for Product, **When** class is used, **Then** equals/hashCode/toString generated automatically
2. **Given** ViewModel launches network request, **When** response arrives, **Then** coroutine `withContext(Dispatchers.Main)` ensures UI update on main thread
3. **Given** extension function `Activity.showToast(msg)` is defined, **When** activity calls it, **Then** no boilerplate needed, one-liner API

**Acceptance Criteria**:
- Data classes used for models (no manual getters/setters)
- Coroutine scopes properly bound to lifecycle (viewModelScope, lifecycleScope)
- Extension functions reduce repetitive UI boilerplate

---

### Edge Cases

- **What happens when user rotates device during Room query?** LiveData should emit latest data without re-querying. No crashes or memory leaks.
- **What happens when app is backgrounded for 10 minutes?** ViewModel is preserved, ViewModels outlive fragments. Backstack is intact on foreground.
- **What happens if Room schema migration fails?** App should not crash; database should remain usable or recreate cleanly.
- **What happens if user clicks button twice rapidly?** Coroutines should deduplicate requests (not launch two queries). Single-threaded operations guaranteed on main thread.
- **What happens on low-end Android 7.0 device?** App should run without lag. No memory leaks on older OS versions. ViewBinding and Room have minimal overhead.

---

## Requirements *(mandatory)*

### Functional Requirements

#### F1: Gradle Build System Modernization
- **Requirement**: Update Gradle plugin from 1.0.0 to 8.1.0 and Gradle wrapper to 8.1.0  
- **Acceptance**: `./gradlew build` succeeds without deprecated API warnings, build time < 2 minutes on clean build
- **Related Story**: US1

#### F2: SDK and Target Version Update
- **Requirement**: Target compileSdk 34 (Android 14), minSdk 24 (Android 7.0), maintain minSdk 24 for device coverage  
- **Acceptance**: Manifest shows correct SDK levels, no deprecation warnings about old SDK targets
- **Related Story**: US1

#### F3: Complete AndroidX Migration
- **Requirement**: Replace all `android.support.v4.*` and `android.support.` imports with `androidx.*` equivalents  
- **Acceptance**: Zero `android.support.*` imports in codebase, all support library classes migrated
- **Related Story**: US1

#### F4: Kotlin Language for All New Code
- **Requirement**: All new classes written in Kotlin, gradual conversion of existing Java files  
- **Acceptance**: New Activities/ViewModels/DAOs are `.kt` files, no `!!` non-null assertion operators in production code
- **Related Story**: US6

#### F5: MVVM Architecture for All Screens
- **Requirement**: Every Activity uses a corresponding ViewModel, no logic in Activity/Fragment, state in LiveData  
- **Acceptance**: `ListasCompraActivity` has `ListasCompraViewModel`, ViewModel holds list state, Activity observes LiveData
- **Related Story**: US2

#### F6: Room Database Layer
- **Requirement**: Room replaces all raw SQLite CRUD. All database access through type-safe DAOs.  
- **Acceptance**: ProductosDAO and ListasDAO are Room DAOs with `@Query` annotations, no SQLiteDatabase objects in app code
- **Related Story**: US3

#### F7: Coroutines for Async Operations
- **Requirement**: All async operations use Kotlin coroutines (viewModelScope, lifecycleScope). AsyncTask completely removed.  
- **Acceptance**: No AsyncTask subclasses exist, all background work via coroutine builders, main thread safety guaranteed
- **Related Story**: US2, US3

#### F8: ViewBinding for View References
- **Requirement**: `buildFeatures { viewBinding true }` enabled, all views accessed via binding object, zero `findViewById()` calls  
- **Acceptance**: `activity.binding.productList` used instead of `findViewById(R.id.productList)`, compile-time safety verified
- **Related Story**: US4

#### F9: Production Code Zero NullPointerExceptions
- **Requirement**: Kotlin nullability enforced. No nullable casts or `!!` operators in production code. Optional types use safe calls `?.` and Elvis `?:`  
- **Acceptance**: Kotlin compiler enforces null safety, no unhandled null dereferences at runtime
- **Related Story**: US2, US4, US6

#### F10: RecyclerView for Lists
- **Requirement**: All list displays use RecyclerView with ListAdapter, not legacy ListView or custom adapters  
- **Acceptance**: Product list and shopping list both use RecyclerView + ListAdapter with ViewHolder pattern
- **Related Story**: US2

---

### Non-Functional Requirements

#### NF1: Build Performance
- **Target**: Clean build time ≤ 120 seconds, incremental build ≤ 30 seconds  
- **Metric**: Measured on standard developer machine (MacBook Pro M1, 16GB RAM)  
- **Related Requirements**: F1

#### NF2: App Startup Time
- **Target**: App launch from cold start ≤ 1500ms, warm start ≤ 500ms on Pixel 6+ (API 34)  
- **Metric**: Measured with `adb shell am start-profiling.trace`  
- **Related Requirements**: F5, F7

#### NF3: Memory Efficiency
- **Target**: App heap usage ≤ 80 MB on main screen (shopping list view), ≤ 120 MB peak during navigation  
- **Metric**: Profiled via Android Studio Memory Profiler, no leaks detected by LeakCanary  
- **Related Requirements**: F5, F6

#### NF4: Database Query Latency
- **Target**: First-time room database open (schema creation) ≤ 500ms, typical query ≤ 50ms  
- **Metric**: Logged via `Room.inMemoryDatabaseBuilder().enableMultiInstanceInvalidation()`  
- **Related Requirements**: F6

#### NF5: Code Coverage
- **Target**: ≥80% code coverage for ViewModel, Repository, and DAO layers  
- **Metric**: Measured by `./gradlew testDebugUnitTestCoverage`  
- **Related Requirements**: F5, F6

#### NF6: Device Compatibility
- **Target**: App runs on Android 7.0 (API 24) through Android 14 (API 34) without crashes  
- **Metric**: Tested on 4 device form factors: phone (4.7"), phablet (6.7"), tablet (10"), foldable  
- **Related Requirements**: F2

#### NF7: Type Safety
- **Target**: 100% of DAO queries are type-safe (parameterized, no string construction)  
- **Metric**: No `db.rawQuery()` or SQL string concatenation in production code  
- **Related Requirements**: F6

#### NF8: Codebase Size Reduction
- **Target**: Kotlin boilerplate reduction of 25-30% vs equivalent Java code  
- **Metric**: Lines of code count before/after migration (excluding generated code)  
- **Related Requirements**: F4, F6

---

## Success Criteria *(mandatory)*

✅ All 6 user stories implemented and passing acceptance scenarios  
✅ Zero production crashes on Android 7.0 - 14 in QA testing  
✅ Build system produces APK in ≤ 120 seconds (clean), ≤ 30 seconds (incremental)  
✅ Database persists shopping lists and products correctly across app kills  
✅ No memory leaks detected in profiler during 5-minute usage scenario  
✅ 80%+ code coverage on ViewModel/Repository/DAO layers  
✅ Zero migration-blocking bugs or tech debt blockers  
✅ All code reviews pass with zero comments about use of `!!`, raw SQL, or nullable casts  
✅ Team demonstrates confidence to onboard new features in modern architecture

---

## Assumptions

- Build system can be updated without breaking CI/CD pipeline  
- Existing Java code can coexist with Kotlin during gradual migration  
- No restrictions on AndroidX version (latest stable is acceptable)  
- Device testing will be performed on both old (API 24) and new (API 34) emulators  
- No third-party libraries prevent migration to modern SDK versions

---

## Open Questions / Clarifications

1. **Backward Compatibility**: Should we maintain app support for API 16-19, or is API 24+ acceptable? *(Currently assumed: API 24+ minimum)*  
2. **Timeline**: Is 4-week migration acceptable, or does business need faster turnaround? *(Currently assumed: 4 weeks)*  
3. **Testing Infrastructure**: Do we have CI/CD pipeline to validate builds and runs tests automatically? *(Currently assumed: Manual testing acceptable during migration)*
