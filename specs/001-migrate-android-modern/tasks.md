---
description: "Task list for Recadero Android migration to modern architecture"
---

# Tasks: Migrate Recadero to Modern Android Architecture

**Input**: Design documents from `specs/001-migrate-android-modern/`  
**Prerequisites**: [plan.md](plan.md) ✅ (required), [spec.md](spec.md) ✅ (required)

**Tests**: Unit + integration tests required for ViewModel, Repository, DAO layers per Constitution Principle IV.  
**Organization**: Tasks grouped by phase and user story to enable sequential delivery and parallel work where possible.

## Format: `[Task ID] [P?] [Phase] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies between tasks)
- **[Phase]**: 0-5 per plan.md phases
- **[Story]**: Which user story (US1-US6) or foundational (FOUND)
- Include exact file paths for implementation

## Path Conventions

- **Source**: `app/src/main/java/org/sirantar/recadero/` (Java) or `app/src/main/kotlin/org/sirantar/recadero/` (Kotlin)
- **Tests**: `app/src/test/java/org/sirantar/recadero/` (unit) or `app/src/androidTest/java/` (instrumentation)
- **Resources**: `app/src/main/res/` (layouts, drawables, values)

---

## Phase 0: Infrastructure & Gradle Modernization (2 days)

**Purpose**: Build system modernization, dependency cleanup, Gradle 8.1.0 readiness.

### Foundational Tasks (MUST complete before ANY other work)

- [ ] **T001** [P] **[Phase 0]** [FOUND] **Backup repository and create tag**
  - Commit current state: `git commit -am "Backup: pre-migration state"`
  - Create annotated tag: `git tag -a backup-$(date +%Y%m%d-%H%M%S) -m "Pre-migration backup"`
  - Verify: `git tag -l | grep backup` shows recent tag
  - **Why first**: Safety. Rollback point if needed.

- [ ] **T002** [P] **[Phase 0]** [FOUND] **Update root build.gradle with modern plugin syntax**
  - File: `build.gradle` (root)
  - Current content uses `buildscript` block with classpath dependencies
  - Replace with modern `plugins { id ... version ... apply false }` block
  - Add repositories: `google()`, `mavenCentral()`
  - Verify: `./gradlew --version` outputs Gradle 8.1.0+
  - Git: Commit with message "chore: update build.gradle root to Gradle 8.1.0 plugin syntax"

- [ ] **T003** [P] **[Phase 0]** [FOUND] **Update app/build.gradle with Android Gradle Plugin 8.1.0**
  - File: `app/build.gradle`
  - Replace entire file with modern plugin DSL:
    - `plugins { id 'com.android.application'; id 'kotlin-android'; id 'kotlin-kapt' }`
    - compileSdk: 34, targetSdk: 34, minSdk: 24
    - Add `buildFeatures { viewBinding true }` (for US4)
    - Add `kotlinOptions { jvmTarget = "11" }`
  - Reference: PLAN_EJECUCION_PASO_A_PASO.md lines 35-95
  - Verify: `./gradlew build` succeeds (may have deprecation warnings, that's OK at this stage)
  - Git: Commit with message "chore: modernize app/build.gradle to AGP 8.1.0"

- [ ] **T004** [P] **[Phase 0]** [US1] **Add AndroidX and Kotlin dependencies to app/build.gradle**
  - File: `app/build.gradle`
  - Add to `dependencies` block:
    ```groovy
    // AndroidX & Core
    implementation 'androidx.core:core-ktx:1.12.0'
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'androidx.activity:activity-ktx:1.8.0'
    implementation 'androidx.fragment:fragment-ktx:1.6.1'
    
    // Lifecycle & ViewModel (for US2, US5)
    implementation 'androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.1'
    implementation 'androidx.lifecycle:lifecycle-livedata-ktx:2.6.1'
    implementation 'androidx.lifecycle:lifecycle-runtime-ktx:2.6.1'
    
    // Room Database (for US3)
    implementation 'androidx.room:room-runtime:2.6.1'
    kapt 'androidx.room:room-compiler:2.6.1'
    implementation 'androidx.room:room-ktx:2.6.1'
    
    // UI & Navigation (for US4, US5)
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    implementation 'androidx.viewpager2:viewpager2:1.0.0'
    implementation 'androidx.drawerlayout:drawerlayout:1.2.0'
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
    implementation 'com.google.android.material:material:1.10.0'
    
    // Coroutines (for US2, US3)
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3'
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3'
    
    // Kotlin stdlib
    implementation 'org.jetbrains.kotlin:kotlin-stdlib:1.9.20'
    
    // Testing
    testImplementation 'junit:junit:4.13.2'
    androidTestImplementation 'androidx.test.ext:junit:1.1.5'
    androidTestImplementation 'androidx.test.espresso:espresso-core:3.5.1'
    ```
  - Git: Commit with message "feat: add AndroidX, Kotlin, Room, LiveData dependencies"

- [ ] **T005** **[Phase 0]** [FOUND] **Clean Gradle cache and sync**
  - Command: `./gradlew clean && ./gradlew build`
  - Expected result: BUILD SUCCESSFUL (< 120 seconds on first run)
  - Verify no support library references in output
  - If build fails, troubleshoot gradle.properties and local.properties

**Phase 0 Checkpoint**: ✅ `./gradlew build` succeeds, app compiles with zero errors

---

## Phase 1: AndroidX Migration (2 days)

**Purpose**: Replace all `android.support.*` imports with `androidx.*`.

### Core AndroidX Migration Tasks

- [ ] **T101** [P] **[Phase 1]** [US1] **Bulk find-replace android.support.v4.app → androidx.fragment.app**
  - Search: `android\.support\.v4\.app\.` (regex)
  - Replace: `androidx.fragment.app.`
  - Scope: `app/src/` (all .java and .kt files)
  - Affected classes: Fragment, FragmentActivity, DialogFragment, FragmentTransaction
  - Git: Commit with message "refactor: migrate android.support.v4.app imports to androidx.fragment.app"

- [ ] **T102** [P] **[Phase 1]** [US1] **Bulk find-replace android.support.v4.widget → androidx.drawerlayout**
  - Search: `android\.support\.v4\.widget\.DrawerLayout` → `androidx.drawerlayout.widget.DrawerLayout`
  - Search: `android\.support\.v4\.widget\.ActionBarDrawerToggle` → `androidx.appcompat.app.ActionBarDrawerToggle`
  - Git: Commit with message "refactor: migrate drawer widget imports to androidx"

- [ ] **T103** [P] **[Phase 1]** [US1] **Bulk find-replace android.support.v4.view → androidx.viewpager2**
  - Search: `android\.support\.v4\.view\.ViewPager` → `androidx.viewpager2.widget.ViewPager2`
  - Search: `android\.support\.v4\.view\.` → `androidx.viewpager2.widget.` (general catch)
  - Git: Commit with message "refactor: migrate ViewPager to androidx.viewpager2"

- [ ] **T104** [P] **[Phase 1]** [US1] **Update AndroidManifest.xml for modern SDK**
  - File: `app/src/main/AndroidManifest.xml`
  - Verify no `uses-sdk` tag with hardcoded minSdkVersion (should come from build.gradle)
  - Update targetSdkVersion if present: `android:targetSdkVersion="34"`
  - Git: Commit with message "chore: update AndroidManifest.xml for API 34"

- [ ] **T105** **[Phase 1]** [US1] **Grep verification: zero support library imports remain**
  - Command: `grep -r "android\.support\." app/src/ --include="*.java" --include="*.kt" | head -20`
  - Expected: zero matches
  - If matches found: manually update missed files
  - Git: Commit with message "build: verify zero android.support imports in codebase" (if needed)

**Phase 1 Checkpoint**: ✅ `grep -r "android.support" app/src/` returns zero matches, `./gradlew build` succeeds

---

## Phase 2: MVVM Core Infrastructure (3 days)

**Purpose**: Establish ViewModel + Repository + Room database layers.

### Room Database Layer (US3 - Database)

- [ ] **T201** [P] **[Phase 2]** [US3] **Create Room database schema - ProductEntity**
  - File: `app/src/main/kotlin/org/sirantar/recadero/database/entity/ProductEntity.kt` (NEW)
  - Define entity with:
    ```kotlin
    @Entity(tableName = "producto")
    data class ProductEntity(
        @PrimaryKey(autoGenerate = true)
        @ColumnInfo(name = "id")
        val id: Int = 0,
        @ColumnInfo(name = "nombre")
        val nombre: String,
        @ColumnInfo(name = "descripcion")
        val descripcion: String? = null,
        @ColumnInfo(name = "precio")
        val precio: Double = 0.0,
        @ColumnInfo(name = "categoria")
        val categoria: String? = null
    )
    ```
  - Reference: EJEMPLOS_ROOM_DATABASE.kt
  - Git: Commit with message "feat: add ProductEntity for Room database"

- [ ] **T202** [P] **[Phase 2]** [US3] **Create Room database schema - ListaCompraEntity**
  - File: `app/src/main/kotlin/org/sirantar/recadero/database/entity/ListaCompraEntity.kt` (NEW)
  - Define entity with id (PK), nombre, fechaCreacion, usuario
  - Reference: EJEMPLOS_ROOM_DATABASE.kt
  - Git: Commit with message "feat: add ListaCompraEntity for shopping lists"

- [ ] **T203** [P] **[Phase 2]** [US3] **Create Room DAO - ProductDAO**
  - File: `app/src/main/kotlin/org/sirantar/recadero/database/dao/ProductDAO.kt` (NEW)
  - Implement interface with @Query, @Insert, @Update, @Delete:
    ```kotlin
    @Dao
    interface ProductDAO {
        @Query("SELECT * FROM producto ORDER BY nombre ASC")
        suspend fun getAllProducts(): List<ProductEntity>
        
        @Query("SELECT * FROM producto WHERE id = :id")
        suspend fun getProductById(id: Int): ProductEntity?
        
        @Insert
        suspend fun insertProduct(product: ProductEntity)
        
        @Update
        suspend fun updateProduct(product: ProductEntity)
        
        @Delete
        suspend fun deleteProduct(product: ProductEntity)
    }
    ```
  - All methods use `suspend` for coroutine compatibility
  - Git: Commit with message "feat: add ProductDAO for type-safe product queries"

- [ ] **T204** [P] **[Phase 2]** [US3] **Create Room DAO - ListaCompraDAO**
  - File: `app/src/main/kotlin/org/sirantar/recadero/database/dao/ListaCompraDAO.kt` (NEW)
  - Similar structure to ProductDAO
  - Include methods: getAllLists(), getListById(id), insertList(), updateList(), deleteList()
  - Git: Commit with message "feat: add ListaCompraDAO for shopping list queries"

- [ ] **T205** [P] **[Phase 2]** [US3] **Create Room Database wrapper class**
  - File: `app/src/main/kotlin/org/sirantar/recadero/database/RecaderoDatabase.kt` (NEW)
  - Define abstract class extending RoomDatabase:
    ```kotlin
    @Database(
        entities = [ProductEntity::class, ListaCompraEntity::class],
        version = 1,
        exportSchema = false
    )
    abstract class RecaderoDatabase : RoomDatabase() {
        abstract fun productDAO(): ProductDAO
        abstract fun listaCompraDAO(): ListaCompraDAO
        
        companion object {
            @Volatile private var instance: RecaderoDatabase? = null
            
            fun getInstance(context: Context): RecaderoDatabase =
                instance ?: synchronized(this) {
                    Room.databaseBuilder(context, RecaderoDatabase::class.java, "recadero.db")
                        .build()
                        .also { instance = it }
                }
        }
    }
    ```
  - Git: Commit with message "feat: add RecaderoDatabase configuration"

### Repository Layer (US2, US3 - Data abstraction)

- [ ] **T206** [P] **[Phase 2]** [FOUND] **Create Repository interface - ProductRepository**
  - File: `app/src/main/kotlin/org/sirantar/recadero/repository/ProductRepository.kt` (NEW)
  - Define interface with abstract methods: getAllProducts(), getProductById(), insertProduct(), etc.
  - Purpose: Decouple ViewModel from Room DAO
  - Git: Commit with message "feat: add ProductRepository interface"

- [ ] **T207** [P] **[Phase 2]** [FOUND] **Implement ProductRepository with Room DAO**
  - File: `app/src/main/kotlin/org/sirantar/recadero/repository/ProductRepositoryImpl.kt` (NEW)
  - Implement ProductRepository using ProductDAO
  - All methods use suspend/coroutines
  - Git: Commit with message "feat: implement ProductRepository with Room integration"

- [ ] **T208** [P] **[Phase 2]** [FOUND] **Create and implement ListaCompraRepository**
  - File: `app/src/main/kotlin/org/sirantar/recadero/repository/ListaCompraRepository.kt` (NEW)
  - File: `app/src/main/kotlin/org/sirantar/recadero/repository/ListaCompraRepositoryImpl.kt` (NEW)
  - Git: Commit with message "feat: add ListaCompraRepository with Room integration"

### ViewModel Base Layer (US2 - State management)

- [ ] **T209** [P] **[Phase 2]** [US2] **Create ListasCompraViewModel**
  - File: `app/src/main/kotlin/org/sirantar/recadero/viewmodel/ListasCompraViewModel.kt` (NEW)
  - Class extends AndroidViewModel
  - Holds state in LiveData<List<ListaCompra>>
  - Methods: loadListas(), addLista(nombre), deleteLista(id)
  - Use viewModelScope.launch for coroutines
  - Git: Commit with message "feat: add ListasCompraViewModel for shopping list state"

- [ ] **T210** [P] **[Phase 2]** [US2] **Create ProductViewModel**
  - File: `app/src/main/kotlin/org/sirantar/recadero/viewmodel/ProductViewModel.kt` (NEW)
  - Holds state in LiveData<List<Product>>
  - Git: Commit with message "feat: add ProductViewModel for product state"

**Phase 2 Checkpoint**: ✅ Room database initializes, DAOs can insert/query without crashes, ViewModels inject via constructor

---

## Phase 3: Core Screens - Kotlin & MVVM (5 days)

**Purpose**: Convert flagship screens to Kotlin + MVVM.

### ListasCompraActivity Kotlin Conversion (US1, US2)

- [ ] **T301** [P] **[Phase 3]** [US1,US2] **Convert ListasCompraActivity.java → ListasCompraActivity.kt**
  - Source file: `app/src/main/java/org/sirantar/recadero/control/activity/ListasCompraActivity.java` (EXISTING)
  - New file: `app/src/main/kotlin/org/sirantar/recadero/control/activity/ListasCompraActivity.kt` (NEW)
  - Implementation:
    - Use ViewBinding (NOT findViewById)
    - Inject ListasCompraViewModel
    - Observe listas LiveData
    - Implement onCreate, onResume lifecycle methods only
    - No business logic in Activity
  - Git: Commit with message "feat: convert ListasCompraActivity to Kotlin + MVVM"
  - **After commit**: Delete old .java file in separate commit

- [ ] **T302** [P] **[Phase 3]** [US1,US2,US10] **Implement RecyclerView adapter with ListAdapter for shopping lists**
  - File: `app/src/main/kotlin/org/sirantar/recadero/ui/adapter/ListasCompraAdapter.kt` (NEW)
  - Extend ListAdapter<ListaCompra, ListasCompraAdapter.ViewHolder>
  - Implement DiffCallback for efficient updates
  - Git: Commit with message "feat: add ListasCompraAdapter with ListAdapter pattern"

- [ ] **T303** **[Phase 3]** [US2] **Update ListasCompraActivity layout for ViewBinding**
  - File: `app/src/main/res/layout/activity_listas_compra.xml`
  - Ensure all views have unique `android:id` attributes
  - Verify no duplicate IDs
  - Test: ViewBinding generates binding class without conflicts
  - Git: Commit with message "chore: prepare activity_listas_compra.xml for ViewBinding"

- [ ] **T304** **[Phase 3]** [US1] **Test ListasCompraActivity on API 34 emulator**
  - Launch app: should see shopping lists screen
  - No crashes in logcat
  - Lists load within 2 seconds
  - Git: (No commit, QA step)

### ProductSelectionActivity Kotlin Conversion (US2)

- [ ] **T305** **[Phase 3]** [US2] **Convert ProductSelectionActivity to Kotlin + MVVM**
  - Current: `app/src/main/java/org/sirantar/recadero/control/activity/ProductSelectionActivity.java`
  - New: `app/src/main/kotlin/org/sirantar/recadero/control/activity/ProductSelectionActivity.kt`
  - Delegate product loading to ProductViewModel
  - Use ViewBinding + RecyclerView
  - Git: Commit with message "feat: convert ProductSelectionActivity to Kotlin + MVVM"

- [ ] **T306** [P] **[Phase 3]** [US2] **Implement RecyclerView adapter for products**
  - File: `app/src/main/kotlin/org/sirantar/recadero/ui/adapter/ProductAdapter.kt` (NEW)
  - Git: Commit with message "feat: add ProductAdapter with ListAdapter pattern"

- [ ] **T307** **[Phase 3]** [US4] **Update ProductSelectionActivity layout for ViewBinding**
  - File: `app/src/main/res/layout/activity_product_selection.xml`
  - Verify all views have IDs
  - Git: Commit with message "chore: prepare product selection layout for ViewBinding"

### ViewPager Migration (US5)

- [ ] **T308** **[Phase 3]** [US5] **Replace ViewPager with ViewPager2 in main navigation**
  - File: `app/src/main/res/layout/activity_navigation_drawer.xml` (or equivalent)
  - Change: `com.android.support.v4.view.ViewPager` → `androidx.viewpager2.widget.ViewPager2`
  - Update associated adapter if present
  - Git: Commit with message "feat: migrate ViewPager to ViewPager2"

- [ ] **T309** **[Phase 3]** [US5] **Implement Navigation component with NavController & nav_graph.xml**
  - File: `app/src/main/res/navigation/nav_graph.xml` (NEW)
  - File: `app/src/main/kotlin/org/sirantar/recadero/navigation/NavController.kt` (NEW)
  - Implementation:
    - Add androidx.navigation dependencies to build.gradle
    - Create nav_graph.xml defining fragment destinations and navigation actions
    - Replace manual FragmentTransaction with NavController navigation
    - Update Activities to host NavHost fragment
    - Configure animations for transitions
  - Reference: androidx.navigation:navigation-fragment-ktx, androidx.navigation:navigation-ui-ktx
  - Git: Commit with message "feat: implement Navigation component for fragment transitions"
  - **Why P3**: Completes US5 acceptance requirements (NavController, animations, backstack)

**Phase 3 Checkpoint**: ✅ Core screens work in Kotlin + MVVM, no crashes on API 34, data loads reactively, rotation preserves state, Navigation component configured

---

## Phase 4: Remaining Screens & Full Kotlin Migration (5 days)

**Purpose**: Convert all remaining Activities/Fragments to Kotlin + MVVM, eliminate AsyncTask completely.

### Remaining Activities (US1, US4)

- [ ] **T401** [P] **[Phase 4]** [US1,US4] **Convert all remaining Activities to Kotlin + MVVM (batch)**
  - List all Activities: `find app/src/main/java -name "*Activity.java" -o -name "*Fragment.java" | sort`
  - For each: Convert to Kotlin, add ViewModel, use ViewBinding
  - Pattern: Same as T301-T307
  - Estimated count: 5-8 activities
  - Git: Multiple commits, one per activity converted

- [ ] **T402** [P] **[Phase 4]** [US1,US6] **Remove all AsyncTask subclasses**
  - Search: `extends AsyncTask` or `class.*Task.*extends`
  - Replace with: `viewModelScope.launch { ... }` or `lifecycleScope.launch { ... }`
  - Test: No runtime exceptions from background operations
  - Git: Commit with message "refactor: remove AsyncTask, migrate to coroutines"

- [ ] **T403** [P] **[Phase 4]** [US1,US4] **Convert remaining Fragments to ViewBinding**
  - Ensure all Fragment.onCreateView() uses ViewBinding
  - No `findViewById()` in Fragment code
  - Git: Commit with message "refactor: migrate Fragments to ViewBinding"

### SQLite DAO Migration to Room (US3)

- [ ] **T404** [P] **[Phase 4]** [US3] **Convert existing DAOs to Room @Dao interfaces**
  - Source: `app/src/main/java/org/sirantar/recadero/modelo/dao/`
  - Current impl: Extends RecaderoSQLHelper, uses SQLiteDatabase directly
  - New impl: Room @Dao interfaces with @Query (already created in T203-T204)
  - Replace all DAO instantiations in Activities: `ProductosDAO(this)` → `room.productDAO()`
  - Git: Commit with message "refactor: replace legacy SQLite DAOs with Room DAOs"

### Remaining Refactoring (US6)

- [ ] **T405** [P] **[Phase 4]** [US6] **Migrate all Java utility classes to Kotlin with idioms**
  - Pattern: Convert helpers, converters, extensions to Kotlin
  - **MUST include**:
    - Data classes (eliminate manual getters/setters/equals/hashCode)
    - Extension functions for repeated patterns (e.g., `Activity.showToast(msg)`, `View.visible(Boolean)`, `List<T>.requireNotEmpty()`)
    - Collection operations: use `forEach`, `map`, `filter` instead of loops
    - String templates instead of concatenation
  - **Verify**: No manual constructor boilerplate, no getter/setter methods
  - Test: T501-T502 verify extension functions and data class usage in ViewModels
  - Git: Batch commit: "refactor: migrate utility classes to Kotlin with idioms (data classes, extensions)"

- [ ] **T406** [P] **[Phase 4]** [US6] **Replace all manual null checking with Kotlin null-safety (Constitution Principle II)**
  - Search: `if (x != null) { ... }` → Replace with `x?.let { ... }`
  - Search: `object!!` → Replace with safe call `object?.method()`, Elvis `object ?: default`, or explicit null check
  - Search: `try { ... } catch(NullPointerException)` → Replace with proper null handling
  - Mission: **Zero non-null assertions (`!!`) in production code** (mandatory per Constitution)
  - **Verify**: No `!!` operators remain via `grep -r "!!" app/src/main --include="*.kt"`
  - Lint config (T520): Will catch any regressions at build time
  - Git: Commit with message "refactor: apply Kotlin null-safety idioms (zero !! operators)"

- [ ] **T407** **[Phase 4]** [US6] **Verify zero .java files remain (except tests)**
  - Command: `find app/src/main -name "*.java" | wc -l`
  - Expected: zero (or minimal)
  - Git: (No commit, verification step)

- [ ] **T408** **[Phase 4]** [FOUND] **Audit codebase for raw SQL remnants (NF7 verification)**
  - Command: `grep -rn "rawQuery\|execSQL" app/src/main --include="*.java" --include="*.kt"`
  - Expected result: Zero matches (100% DAO type-safety verified)
  - If matches found: Refactor to use Room @Query or update DAO
  - **Blocks**: NF7 acceptance (100% type-safe DAO queries)
  - Git: Commit with message "chore: verify 100% type-safe DAO queries (no raw SQL)" (if matches found and fixed)
  - **Why Phase 4**: Follows DAO conversion (T404), ensures all queries are type-safe before testing

**Phase 4 Checkpoint**: ✅ 100% Activities/Fragments in Kotlin, zero AsyncTask, all data ops through Room, zero .java files in main src, zero raw SQL queries

---

## Phase 5: Testing, Documentation & Polish (3 days)

**Purpose**: Comprehensive testing, 80%+ code coverage, documentation, performance optimization.

### Unit Tests - ViewModel Layer (US2)

- [ ] **T501** [P] **[Phase 5]** [US2] **Create unit tests for ListasCompraViewModel**
  - File: `app/src/test/kotlin/org/sirantar/recadero/viewmodel/ListasCompraViewModelTest.kt` (NEW)
  - Tests:
    - `testLoadListas()`: Verifies lists load via LiveData
    - `testAddLista()`: Verifies new list added to state
    - `testDeleteLista()`: Verifies list removed from state
  - Use Mockito/MockK for Repository mocking
  - Verify LiveData emissions with TestObserver or InstantExecutorRule
  - Git: Commit with message "test: add ListasCompraViewModel unit tests"

- [ ] **T502** [P] **[Phase 5]** [US2] **Create unit tests for ProductViewModel**
  - File: `app/src/test/kotlin/org/sirantar/recadero/viewmodel/ProductViewModelTest.kt` (NEW)
  - Similar pattern to T501
  - Git: Commit with message "test: add ProductViewModel unit tests"

### Integration Tests - Repository + Room (US3)

- [ ] **T503** [P] **[Phase 5]** [US3] **Create Room DAO integration tests**
  - File: `app/src/androidTest/kotlin/org/sirantar/recadero/database/ProductDAOTest.kt` (NEW)
  - Tests:
    - `testInsertAndRetrieve()`: Insert product, verify retrieved correctly
    - `testUpdate()`: Update product, verify changes persist
    - `testDelete()`: Delete product, verify not retrievable
  - Use @RunWith(AndroidJUnit4::class), @get:Rule val database: RoomDatabase
  - Git: Commit with message "test: add ProductDAO integration tests"

- [ ] **T504** [P] **[Phase 5]** [US3] **Create ListaCompraDAO integration tests**
  - File: `app/src/androidTest/kotlin/org/sirantar/recadero/database/ListaCompraDAOTest.kt` (NEW)
  - Git: Commit with message "test: add ListaCompraDAO integration tests"

### UI Instrumentation Tests (US1, US2)

- [ ] **T505** **[Phase 5]** [US1,US2] **Create UI test for shopping lists screen**
  - File: `app/src/androidTest/kotlin/org/sirantar/recadero/ui/ListasCompraActivityTest.kt` (NEW)
  - Tests:
    - `testListasLoadAtStartup()`: Lists visible immediately
    - `testFABAddsNewList()`: Click FAB, new list appears
    - `testSwipeDelete()`: Swipe list, deleted
  - Use Espresso: onView().check(), perform(click()), etc.
  - Git: Commit with message "test: add ListasCompraActivity UI tests"

- [ ] **T516** **[Phase 5]** [US3] **Test Room schema migration failure recovery**
  - File: `app/src/androidTest/kotlin/org/sirantar/recadero/database/RoomMigrationTest.kt` (NEW)
  - Tests:
    - `testSchemaCreationHandlesCorruption()`: Simulate corrupt database, verify graceful recreation
    - `testOnDowngradeCallback()`: Verify onDowngrade() doesn't crash on lower schema version
  - Verify app doesn't crash, database recreates cleanly
  - **Blocks**: Edge case #3 "What happens if Room schema migration fails?"
  - Git: Commit with message "test: add Room schema migration failure recovery tests"

- [ ] **T517** **[Phase 5]** [US2] **Test double-click deduplication in ViewModel**
  - File: `app/src/test/kotlin/org/sirantar/recadero/viewmodel/DoubleClickTest.kt` (NEW)
  - Tests:
    - `testAddListDebounce()`: Click add button twice rapidly, only one coroutine launches
    - `testProductLoadDeduplication()`: Verify single Room query despite multiple clicks
  - Implement debouncing in T209/T210 ViewModel: wait 300ms before accepting new clicks
  - **Blocks**: Edge case #4 "What happens if user clicks button twice rapidly?"
  - Git: Commit with message "test: verify double-click deduplication yields single operation"

- [ ] **T518** **[Phase 5]** [US5] **Test Navigation back/forward and backstack integrity**
  - File: `app/src/androidTest/kotlin/org/sirantar/recadero/ui/NavigationTest.kt` (NEW)
  - Tests:
    - `testBackButtonPopsPreviousFragment()`: Back button returns to previous fragment
    - `testBackstackNotContainsDestroyedFragments()`: Verify no leaked fragment references
    - `testNavigationAnimationsSmooth()`: Verify animation duration ≤300ms per Material Design
  - Use androidx.navigation.testing, FragmentScenario
  - **Blocks**: US5 Acceptance Scenario 2 (back navigation works correctly)
  - Git: Commit with message "test: verify Navigation component backstack and animation behavior"

- [ ] **T519** **[Phase 5]** [FOUND] **Test app background/foreground lifecycle preservation**
  - File: `app/src/androidTest/kotlin/org/sirantar/recadero/lifecycle/LifecycleTest.kt` (NEW)
  - Tests:
    - `testViewModelPreservedOnBackground()`: Background app for 10+ seconds, ViewModel state intact
    - `testBackstackIntactAfterBackground()`: Backstack preserved, no crashed fragments
    - `testDataNotReloadedOnForeground()`: Foreground app, no redundant database queries
  - Use Espresso, simulate background with `Thread.sleep(10000)`
  - **Blocks**: Edge case #2 "What happens when app is backgrounded for 10+ minutes?"
  - Git: Commit with message "test: verify lifecycle preservation across background/foreground transitions"

### Coverage & Performance

- [ ] **T506** **[Phase 5]** [FOUND] **Generate code coverage report**
  - Command: `./gradlew testDebugUnitTestCoverage`
  - Target: ≥80% for ViewModel, Repository, DAO packages
  - Review report: `app/build/reports/coverage/index.html`
  - If <80%: Add additional tests (edge cases, error paths)
  - Git: (No commit, metrics step)

- [ ] **T507** **[Phase 5]** [FOUND] **Profile build time (NF1 verification)**
  - Command: `./gradlew build --profile`
  - Location: `build/reports/profile/profile-*.html`
  - Target: ≤120 seconds clean, ≤30 seconds incremental
  - Document: If regression, identify bottleneck (Kotlin compilation, Room codegen, etc.)
  - **Blocks**: NF1 build performance acceptance
  - Git: (No commit, performance baseline)

- [ ] **T508** **[Phase 5]** [FOUND] **Profile app memory usage (NF3 verification)**
  - Android Studio Profiler: Memory tab
  - Test: Launch app → View shopping lists → Rotate device → Background/foreground cycle
  - Target: ≤80MB steady, ≤120MB peak
  - Verify: No memory leaks detected by LeakCanary
  - **Blocks**: NF3 memory efficiency acceptance
  - Git: (No commit, performance validation)

- [ ] **T515** **[Phase 5]** [FOUND] **Measure Room DAO query latency (NF4 verification)**
  - File: `app/src/androidTest/kotlin/org/sirantar/recadero/database/PerformanceTest.kt` (NEW)
  - Tests:
    - `testSchemaCreationLatency()`: Measure Room database first-open time, target ≤500ms
    - `testTypicalQueryLatency()`: Measure SELECT queries (getAllProducts, etc.), target ≤50ms
  - Log query times, verify against thresholds
  - If latencies exceed targets: Investigate Room codegen, add database indexes if needed
  - **Blocks**: NF4 database query latency acceptance (≤500ms schema creation, ≤50ms typical query)
  - Git: Commit with message "test: add Room DAO performance benchmarks (NF4)"

- [ ] **T521** **[Phase 5]** [FOUND] **Measure app startup latency (NF2 verification)**
  - Use Android Studio Profiler or `adb shell am start-profiling`
  - Test: Cold start (kill app, launch) and warm start (background 2 sec, relaunch)
  - Measure from app process start to UI fully rendered
  - Target: ≤1500ms cold start, ≤500ms warm start
  - If latency exceeds targets: Profile to identify bottlenecks (Room initialization, ViewModel creation, layout inflation)
  - **Blocks**: NF2 app startup latency acceptance
  - Git: Commit with message "perf: measure app startup latency (NF2), document baseline"

### Null-Safety & Linting (NON-NEGOTIABLE per Constitution Principle II)

- [ ] **T520** **[Phase 5]** [FOUND] **Configure Android Lint rule to flag `!!` operators as build errors**
  - File: `app/build.gradle` kotlinOptions or lint.xml
  - Add lint rule: Flag non-null assertion (`!!`) as ERROR (not WARNING)
  - Add code review checklist: "Verify zero `!!` operators in production code"
  - Purpose: Enforce Constitution Principle II (Type-Safety Mandatory) at build time
  - Verify: `./gradlew lint` catches any `!!` usage and fails build
  - **Blocks**: F9 acceptance (zero NullPointerExceptions via null-safety)
  - Git: Commit with message "chore: configure lint rule to enforce null-safety (Constitution Principle II)"

### Documentation & Knowledge Transfer

- [ ] **T509** [P] **[Phase 5]** [FOUND] **Update GUIA_MIGRACION_ANDROID_MODERNO.md with migration results and sync example files**
  - Add section: "Migration Completed - Lessons Learned"
  - Document: Time spent per phase, blockers encountered, solutions applied
  - Update FAQ_Y_TROUBLESHOOTING.md with any runtime issues discovered
  - **IMPORTANT**: Sync example files to match final implementation:
    - EJEMPLOS_KOTLIN_MIGRACION.kt: Update with final Kotlin patterns
    - EJEMPLOS_VIEWMODEL.kt: Update with final ViewModel implementation
    - EJEMPLOS_ROOM_DATABASE.kt: Update with final Room entities/DAOs
  - Verify: Examples match production code exactly, no outdated syntax
  - Git: Commit with message "docs: update migration guide and sync example files with final implementation"

- [ ] **T510** [P] **[Phase 5]** [FOUND] **Create code examples file for MVVM patterns**
  - File: `EJEMPLOS_MVVM_PATRONES.kt` (in repo root for reference)
  - Showcase: ViewModel injection, LiveData observation, coroutine usage, Repository pattern
  - Include: Extension functions, data classes, coroutine scope management
  - Purpose: Reference for future features using MVVM architecture
  - Git: Commit with message "docs: add MVVM pattern examples for future features"

- [ ] **T511** **[Phase 5]** [FOUND] **Team documentation & training**
  - Create: Internal wiki page or markdown documenting architecture decisions
  - Include: When to use ViewModel, how to write DAOs, coroutine best practices
  - Git: (Knowledge base, not committed)

### Final QA & Release Prep

- [ ] **T512** **[Phase 5]** [FOUND] **Manual QA testing - all screens on 4 device configurations (NF6)**
  - Test matrix: 2 form factors × 2 Android versions
    - **Device configs**: Phone (4.7") + Tablet (10") × API 24 + API 34 = 4 configurations
  - Test scenarios per config:
    - Shopping lists screen: load, add, delete, rotate
    - Product selection: select products for list
    - Navigation: drawer, fragments, back stack, back button
    - Data persistence: kill app, relaunch, data intact
    - Lifecycle: background app 10+ sec, relaunch, state preserved
  - Expected: Zero crashes on all configs, all data persists, smooth animations, no UI glitches
  - **Blocks**: NF6 device compatibility (API 24-34) and edge cases #1,#2,#5
  - Git: (No commit, QA sign-off with test matrix documentation)

- [ ] **T513** **[Phase 5]** [FOUND] **Verify builds for emulator + physical devices**
  - Emulator: API 24 (Android 7.0), API 34 (Android 14)
  - Command: `./gradlew assembleDebug && adb install app/build/outputs/apk/debug/app-debug.apk`
  - Git: (No commit, device validation)

- [ ] **T514** **[Phase 5]** [FOUND] **Measure codebase size reduction and create final metrics report**
  - Compare LOC before/after migration:
    - Display baseline (captured in T001): `cloc app/src/main/java` result
    - Measure final: `cloc app/src/main/kotlin`
    - Calculate reduction: ((baseline - final) / baseline) × 100%
    - **Blocks**: NF8 acceptance (25-30% reduction target)
  - Document in RESUMEN_EJECUTIVO.md: Before/after metrics, performance improvements, coverage
  - Screenshot: Build time improvements, memory usage before/after
  - Git: Commit with message "docs: add final migration metrics (LOC reduction, performance gains)"

- [ ] **T522** **[Phase 5]** [FOUND] **Create release branch and tag**
  - Create tag: `git tag -a v2.0.0-migration -m "Migration to modern Android: API 34, Kotlin, MVVM, Room, ≥80% coverage"`
  - Create branch: `git checkout -b release/2.0.0-migration`
  - Document changes in CHANGELOG: Migration summary, benefits, breaking changes (none expected)
  - Git: `git push origin 001-migrate-android-modern release/2.0.0-migration v2.0.0-migration`

**Phase 5 Checkpoint**: ✅ ≥80% test coverage, zero memory leaks, build time optimized, all screens tested, release branch ready

---

## Task Dependencies & Critical Path

```
CRITICAL PATH (must complete in order):
  T001 → T002/T003 → T004 → T005 → [T101-T105] → T201-T210 → T301-T308 → T401-T407 → T501-T514

PARALLEL OPPORTUNITIES:
  Phase 0: T001, T002/T003 can start after backup, then T004 in parallel
  Phase 1: T101-T104 can all run in parallel (different file groups)
  Phase 2: T201-T208 can run in parallel (separate entities/DAOs)
  Phase 3: T301-T307 mostly sequential (ListasCompra first, then Products)
  Phase 4: T401-T406 mostly parallel (different activities/utilities)
  Phase 5: T501-T508 can run in parallel after previous phase commits
```

---

## Troubleshooting Guide

| Issue | Resolution | Task |
|-------|-----------|------|
| **Gradle sync fails after T003** | Clear IDE cache: Invalidate Caches + Restart | T005 |
| **Room DAO conflict with existing DAO** | Run old and new DAOs in parallel during Phase 3-4, cut over gradually | T404 |
| **Memory leak detected in Profiler** | Review ViewModel lifecycle, ensure coroutines cancelled in onCleared() | T508 |
| **ViewBinding errors on build** | Rebuild project, check layout XML for invalid IDs | T303 |
| **Test failures in CI/CD** | May need Android SDK API levels installed, update GitHub Actions config | T506 |

---

## Success Criteria

✅ All 14 task phases (T001-T514) completed  
✅ Zero production crashes on API 24 + API 34  
✅ App builds cleanly in ≤120 sec (clean), ≤30 sec (incremental)  
✅ ≥80% code coverage for MVVM layers  
✅ All unit + integration tests passing  
✅ Zero memory leaks in profiler  
✅ Release branch created and tagged as v2.0.0-migration  
✅ Team trained on Kotlin, MVVM, Room, coroutines patterns  

