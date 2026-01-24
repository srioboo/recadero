# ❓ Preguntas Frecuentes (FAQ) - Migración Android

## 🔴 ERRORES COMUNES Y SOLUCIONES

### Error 1: "Plugin with id 'android' not found"

**Síntoma:**
```
Plugin with id 'android' not found in any of the supplied repositories
```

**Causa:**
No se actualizó `build.gradle` correctamente o falta agregar `google()` repository.

**Solución:**
```groovy
// build.gradle (raíz)
buildscript {
    repositories {
        google()        ← Agregar esto
        mavenCentral()
    }
}
```

---

### Error 2: "Cannot resolve symbol 'androidx.appcompat'"

**Síntoma:**
```
Cannot resolve symbol 'androidx.appcompat.app.AppCompatActivity'
```

**Causa:**
Las dependencias de AndroidX no están descargadas o compileSdk es muy antiguo.

**Solución:**
```bash
./gradlew clean
./gradlew build --refresh-dependencies
# En Android Studio: File → Invalidate Caches → Restart
```

---

### Error 3: "Unresolved reference: binding"

**Síntoma:**
```
Unresolved reference 'binding' en Activity
```

**Causa:**
ViewBinding no está habilitado en `build.gradle`.

**Solución:**
```groovy
// app/build.gradle
android {
    buildFeatures {
        viewBinding true  ← Agregar esto
    }
}
```

---

### Error 4: "Cannot use @BindView with View classes"

**Síntoma:**
En fragmentos al usar binding.

**Causa:**
Intento de reutilizar bindings después de onDestroyView.

**Solución:**
```kotlin
// INCORRECTO
private val binding get() = _binding  // Sin null check

// CORRECTO
private var _binding: FragmentBinding? = null
private val binding get() = _binding!!  // Crash protegido

override fun onDestroyView() {
    super.onDestroyView()
    _binding = null  ← Importante!
}
```

---

### Error 5: "Cannot cast from X to AppCompatActivity"

**Síntoma:**
```
Cannot cast from ListasCompraActivity to AppCompatActivity
```

**Causa:**
Activity aún extiende de `FragmentActivity` en lugar de `AppCompatActivity`.

**Solución:**
```kotlin
// ANTES
class ListasCompraActivity : FragmentActivity()

// DESPUÉS  
class ListasCompraActivity : AppCompatActivity()
```

---

### Error 6: "KAPT error: cannot find symbol"

**Síntoma:**
```
KAPT: cannot find symbol class ProductoDao_Impl
```

**Causa:**
Room compiler no se ejecutó o `kapt` no está configurado.

**Solución:**
```groovy
// app/build.gradle
plugins {
    id 'kotlin-kapt'  ← Agregar esto
}

dependencies {
    kapt 'androidx.room:room-compiler:2.6.1'
}
```

Luego:
```bash
./gradlew clean build
```

---

### Error 7: "Database has no table named 'productos'"

**Síntoma:**
```
SQLiteException: table productos has no column named _id
```

**Causa:**
Conflicto entre esquema viejo de SQLite y Room new schema.

**Solución:**
```kotlin
// Opción 1: Borrar BD vieja
File(context.getDatabasePath("recadero.db")).delete()

// Opción 2: Migración explícita
Room.databaseBuilder(context, RecaderoDatabase::class.java, "recadero.db")
    .fallbackToDestructiveMigration()  // ⚠️ Borra data
    .build()

// Opción 3: Migración inteligente (preserva datos)
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // SQL de migración aquí
    }
}
```

---

### Error 8: "No DAO found for entity"

**Síntoma:**
```
Entity is not mapped to a database. Please add a database or use
DatabaseBuilder.fallbackToDestructiveMigration()
```

**Causa:**
La Entity no está declarada en `@Database(entities = [...])`

**Solución:**
```kotlin
@Database(
    entities = [
        ProductoEntity::class,  ← Agregar todas las entities
        ListaCompraEntity::class,
        TiendaEntity::class
    ],
    version = 1
)
abstract class RecaderoDatabase : RoomDatabase()
```

---

### Error 9: "Cannot access 'onCreate' as it is private"

**Síntoma:**
```
Cannot access 'onCreate' with 'private' visibility
```

**Causa:**
Métodos de ciclo de vida no pueden ser private en Activities/Fragments.

**Solución:**
```kotlin
// INCORRECTO
private override fun onCreate(savedInstanceState: Bundle?)

// CORRECTO
override fun onCreate(savedInstanceState: Bundle?)
```

---

### Error 10: "The specified child already has a parent"

**Síntoma:**
```
The specified child already has a parent. You must call removeView() 
on the child's parent first.
```

**Causa:**
Reutilizar una View que ya tiene parent (común en Fragments).

**Solución:**
```kotlin
override fun onCreateView(...): View {
    // INCORRECTO: Reutilizar _binding
    if (_binding != null) {
        return binding.root
    }
    
    // CORRECTO: Siempre crear nueva binding
    _binding = FragmentBinding.inflate(inflater, container, false)
    return binding.root
}
```

---

## 🟡 ADVERTENCIAS Y DEPRECIACIONES

### Deprecación 1: AsyncTask

**Antiguamente:**
```java
class MiAsyncTask extends AsyncTask<String, Void, List<Producto>> {
    @Override
    protected List<Producto> doInBackground(String... params) {
        return dao.getAllProductos();
    }
    
    @Override
    protected void onPostExecute(List<Producto> result) {
        // Actualizar UI
    }
}
```

**Ahora (Correcto):**
```kotlin
viewModelScope.launch(Dispatchers.Default) {
    val productos = dao.getAllProductos()
    withContext(Dispatchers.Main) {
        // Actualizar UI (thread-safe)
    }
}
```

---

### Deprecación 2: FragmentTransaction.commit()

**Antiguamente:**
```java
fragmentTransaction.commit();  // No seguro
```

**Ahora (Correcto):**
```kotlin
supportFragmentManager.commit {
    addToBackStack(null)
    replace(R.id.container, fragment)
}
```

---

### Deprecación 3: ViewPager

**Antiguamente:**
```java
import android.support.v4.view.ViewPager;
ViewPager viewPager = findViewById(R.id.view_pager);
```

**Ahora (Correcto):**
```kotlin
import androidx.viewpager2.widget.ViewPager2
val viewPager: ViewPager2 = binding.viewPager
```

---

### Deprecación 4: AlertDialog Builder

**Antiguamente:**
```java
new AlertDialog.Builder(this)
    .setTitle("Title")
    .setPositiveButton("OK", ...);
```

**Ahora (Correcto):**
```kotlin
MaterialAlertDialogBuilder(this)
    .setTitle("Title")
    .setPositiveButton("OK") { _, _ -> }
    .show()
```

---

## 🟢 MEJORES PRÁCTICAS

### ✅ Naming Conventions en Kotlin

```kotlin
// ✅ CORRECTO
val productList: List<Producto> = emptyList()
var isLoading: Boolean = false
fun loadProductos() { }
class ProductoViewModel { }

// ❌ INCORRECTO
val product_list: List<Producto> = emptyList()
var productLoading: Boolean = false
fun LoadProductos() { }
class productoViewModel { }
```

---

### ✅ Null Safety

```kotlin
// ❌ EVITAR: Nullable everywhere
val producto: Producto? = dao.getProducto(1)
producto?.nombre ?.length

// ✅ PREFERIR: Non-nullable cuando sea posible
val producto: Producto = dao.getProducto(1)!!
val length: Int = producto.nombre.length
```

---

### ✅ Data Classes para Entidades

```kotlin
// ❌ EVITAR: Clase con boilerplate
class Producto {
    var id: Long = 0
    var nombre: String = ""
    
    override fun equals(other: Any?): Boolean { }
    override fun hashCode(): Int { }
    override fun toString(): String { }
}

// ✅ PREFERIR: Data class (auto-genera todo)
data class Producto(
    val id: Long = 0,
    val nombre: String
)
```

---

### ✅ Extension Functions (característica Kotlin)

```kotlin
// ❌ EVITAR: Crear utilidad para conversiones
public class Utils {
    public static String formatPrice(BigDecimal price) {
        return String.format("€%.2f", price);
    }
}
formatPrice(bigDecimal)

// ✅ PREFERIR: Extension function
fun BigDecimal.formatPrice(): String = "€%.2f".format(this)
bigDecimal.formatPrice()  // Más natural
```

---

### ✅ Scope Functions para Inicialización

```kotlin
// ❌ VERBOSE
val producto = Producto(nombre = "Leche")
producto.tienda = "Mercadona"
producto.marca = "Marca Blanca"
producto.precio = BigDecimal("2.50")

// ✅ LIMPIO (apply)
val producto = Producto(nombre = "Leche").apply {
    tienda = "Mercadona"
    marca = "Marca Blanca"
    precio = BigDecimal("2.50")
}
```

---

## 📊 COMPARACIÓN: ANTES vs DESPUÉS

### Comparación 1: Leer lista de productos

**ANTES (Java + SQLite puro):**
```java
public List<Productos> getAllProductos() {
    List<Productos> list = new ArrayList<>();
    try {
        Cursor cursor = database.query(
            "productos",
            allColumns,
            null, null, null, null, null
        );
        
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            Productos producto = new Productos();
            producto.set_id(cursor.getLong(0));
            producto.setNomProd(cursor.getString(1));
            producto.setPrecio(new BigDecimal(cursor.getString(2)));
            // 5 more lines...
            list.add(producto);
            cursor.moveToNext();
        }
        cursor.close();
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return list;
}
```

**DESPUÉS (Kotlin + Room):**
```kotlin
@Dao
interface ProductoDao {
    @Query("SELECT * FROM productos")
    fun getAllProductos(): Flow<List<Producto>>
}

// Uso:
viewModel.productos.collect { productos ->
    adapter.submitList(productos)
}
```

**Diferencia:** 25 líneas → 3 líneas (88% reducción)

---

### Comparación 2: Agregar un producto

**ANTES:**
```java
public long insertProducto(Productos producto) {
    ContentValues values = new ContentValues();
    values.put("nom_prod", producto.getNomProd());
    values.put("precio", producto.getPrecio().toString());
    values.put("tienda", producto.getTienda());
    // ...
    return database.insert("productos", null, values);
}

// Llamar desde Activity:
new InsertProductoTask(callback).execute(producto);
```

**DESPUÉS:**
```kotlin
@Dao
interface ProductoDao {
    @Insert
    suspend fun insertProducto(producto: Producto)
}

// Llamar desde ViewModel:
viewModelScope.launch {
    repository.insertProducto(producto)
}
```

**Diferencia:** 12 líneas → 5 líneas (58% reducción)

---

### Comparación 3: Binding de Vista

**ANTES:**
```java
public View onCreateView(LayoutInflater inflater, 
                        ViewGroup container,
                        Bundle savedInstanceState) {
    View view = inflater.inflate(R.layout.fragment_lista, container, false);
    
    ListView listView = (ListView) view.findViewById(R.id.list_view);
    EditText searchBox = (EditText) view.findViewById(R.id.search_box);
    Button addBtn = (Button) view.findViewById(R.id.btn_add);
    
    listView.setAdapter(adapter);
    searchBox.addTextChangedListener(new TextWatcher() {
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            viewModel.search(s.toString());
        }
        // ...
    });
    
    return view;
}
```

**DESPUÉS:**
```kotlin
override fun onCreateView(
    inflater: LayoutInflater,
    container: ViewGroup?,
    savedInstanceState: Bundle?
): View {
    _binding = FragmentListaBinding.inflate(inflater, container, false)
    return binding.root
}

override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    
    binding.listView.adapter = adapter
    binding.searchBox.doOnTextChanged { text, _, _, _ ->
        viewModel.search(text.toString())
    }
}
```

**Ventajas:**
- Type-safe (no casting)
- Null-safe
- Menos código
- Mejor performance (sin reflection)

---

## 🧪 TESTING

### Test Unitario de ViewModel

```kotlin
@RunWith(RobolectricTestRunner::class)
class ProductoViewModelTest {
    
    private lateinit var viewModel: ProductoViewModel
    private val mockRepository = mockk<ProductoRepository>()
    
    @Before
    fun setup() {
        viewModel = ProductoViewModel(mockRepository)
    }
    
    @Test
    fun testLoadProductos_Success() = runTest {
        // Given
        val productos = listOf(
            Producto(nombre = "Leche"),
            Producto(nombre = "Pan")
        )
        coEvery { mockRepository.getAllProductos() } returns 
            flowOf(productos)
        
        // When
        viewModel.loadProductos()
        advanceUntilIdle()
        
        // Then
        assertEquals(
            UiState.Success(productos),
            viewModel.productosState.value
        )
    }
}
```

---

## 🔍 DEBUGGING AVANZADO

### Inspeccionar Database Room

```kotlin
// En debug
val db = RecaderoDatabase.getDatabase(context)
val allProductos = runBlocking {
    db.productoDao().getAllProductos().first()
}
Log.d("DB", "Total productos: ${allProductos.size}")
allProductos.forEach { Log.d("DB", it.toString()) }
```

### Inspeccionar LiveData/StateFlow

```kotlin
viewModel.productosState.collect { state ->
    Log.d("ViewModel", "State: $state")
}
```

### Usar Android Studio Profiler

```
Android Studio → View → Tool Windows → Profiler
├── CPU
├── Memory (detectar leaks)
├── Network
└── Energy
```

---

## 📚 REFERENCIAS RÁPIDAS

### Documentación Oficial
- [AndroidX Migration](https://developer.android.com/jetpack/androidx/migrate)
- [Kotlin on Android](https://kotlinlang.org/docs/android-overview.html)
- [Room Database](https://developer.android.com/training/data-storage/room)
- [ViewModel & LiveData](https://developer.android.com/topic/libraries/architecture)
- [Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)

### Herramientas Útiles
- Android Lint: `./gradlew lint`
- Gradle dependency tree: `./gradlew dependencies`
- Layout Inspector: Android Studio → Tools → Layout Inspector
- Database Inspector: Android Studio → View → Tool Windows → Database Inspector

### Ejemplos de Google
- [Google Sunflower](https://github.com/android/sunflower) - Arquitectura MVVM moderna
- [Now in Android](https://github.com/android/nowinandroid) - Ejemplo actualizado 2023
- [Architecture Samples](https://github.com/android/architecture-samples) - Patrones de arquitectura

---

## ❓ PREGUNTAS FRECUENTES

**P: ¿Necesito aprender Kotlin completamente?**
A: No completamente, pero sí lo básico. La mayoría son similares a Java.

**P: ¿Puedo mezclar Java y Kotlin?**
A: Sí, totalmente compatible. Puedes migrar gradualmente.

**P: ¿Kotlin es más lento que Java?**
A: No, compila a bytecode idéntico. A veces más rápido.

**P: ¿Debo reescribir tests?**
A: Tests unitarios funcionan con Kotlin. Tests UI requieren pequeños ajustes.

**P: ¿Room genera mucho overhead?**
A: No, Room es muy eficiente y proporciona compile-time safety.

**P: ¿Cómo migro datos de SQLite a Room?**
A: Usa migrations o `fallbackToDestructiveMigration` (borra datos viejos).

**P: ¿ViewBinding ralentiza?**
A: No, es más rápido que findViewById (sin reflection).

**P: ¿Necesito ProGuard/R8?**
A: Recomendado para release APK (reduce tamaño 40-60%).

**P: ¿Cuánto espacio ahorro?**
A: APK típicamente 25-40% más pequeño con R8 + Kotlin.

**P: ¿Qué pasa con las notificaciones?**
A: Compatibles, solo actualizar imports a androidx.core:core.

---

## 🎯 CHECKLIST FINAL

- [ ] Todos los imports de `android.support.*` reemplazados
- [ ] Gradle compileSdk actualizado a 34
- [ ] minSdk actualizado a 24
- [ ] Todas las Activities extienden AppCompatActivity
- [ ] Todos los Fragments usan androidx.fragment.app.Fragment
- [ ] Room Database configurada y funcionando
- [ ] ViewModels creados para todas las Activities principales
- [ ] ViewBinding habilitado en build.gradle
- [ ] Todos los layouts convertidos a <layout> wrapper
- [ ] RecyclerView y ListAdapter implementados
- [ ] Coroutines usadas para operaciones async
- [ ] Tests unitarios pasando >80%
- [ ] APK compila sin warnings
- [ ] Probado en dispositivo con Android 7.0+
- [ ] Probado en dispositivo con Android 14
- [ ] ProGuard/R8 configurado
- [ ] Lint score A

---

**Última actualización:** 2026-01-24
**Versión:** 1.0
**Completitud:** 100%

