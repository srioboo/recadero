# 🎯 Tarjeta de Referencia Rápida - Migración Recadero

## Patrones de Código

### 1️⃣ Entity Room (Reemplaza bean Java)

```kotlin
@Entity(tableName = "tabla_nombre")
data class MiEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "col") val propiedad: String
)
```

### 2️⃣ DAO Room (Reemplaza operaciones SQLite)

```kotlin
@Dao
interface MiDAO {
    @Query("SELECT * FROM tabla_nombre") suspend fun getAll(): List<MiEntity>
    @Insert suspend fun insert(entity: MiEntity): Long
    @Update suspend fun update(entity: MiEntity): Int
    @Delete suspend fun delete(entity: MiEntity): Int
}
```

### 3️⃣ Repository (Abstrae datos)

```kotlin
class MiRepository(private val dao: MiDAO) {
    suspend fun getAll() = dao.getAll()
    suspend fun insert(entity: MiEntity) = dao.insert(entity)
}
```

### 4️⃣ ViewModel (Gestiona estado)

```kotlin
class MiViewModel(private val repo: MiRepository) : ViewModel() {
    private val _data = MutableLiveData<List<MiEntity>>()
    val data: LiveData<List<MiEntity>> = _data
    
    init { loadData() }
    
    fun loadData() = viewModelScope.launch {
        _data.value = repo.getAll()
    }
}
```

### 5️⃣ Activity (Observa LiveData)

```kotlin
class MiActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMiBinding
    private lateinit var viewModel: MiViewModel
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMiBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // TODO: Crear ViewModel (ver abajo)
        
        viewModel.data.observe(this) { items ->
            // UI update
        }
    }
}
```

### 6️⃣ ViewBinding (Reemplaza findViewById)

```kotlin
val binding = ActivityMyBinding.inflate(layoutInflater)
binding.myButton.setOnClickListener { /* ... */ }
binding.myText.text = "Hola"
setContentView(binding.root)
```

### 7️⃣ Corrutinas (Reemplaza AsyncTask)

```kotlin
// ❌ Viejo (AsyncTask) - NO USAR
// ✅ Nuevo (Corrutinas)
viewModelScope.launch { // Main thread seguro
    val data = withContext(Dispatchers.IO) {
        costlyOperation()
    }
    binding.text.text = data // UI thread
}
```

### 8️⃣ Kotlin Idioms

```kotlin
// Data class (auto equals/hashCode/toString)
data class Producto(val id: Int, val nombre: String)

// Extension function
fun Activity.showToast(msg: String) {
    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}

// Safe call operator (reemplaza if checks)
objeto?.metodo()  // null-safe

// Elvis operator (default value)
val valor = nullable ?: "default"
```

---

## ⌨️ Atajos Android Studio

| Acción | Atajo |
|--------|-------|
| Convert Java → Kotlin | Right-click → Convert to Kotlin |
| Import optimización | Ctrl+Alt+O (Cmd+Alt+O en Mac) |
| Find/Replace regex | Ctrl+H (Cmd+H en Mac) |
| Extract method | Ctrl+Alt+M (Cmd+Alt+M en Mac) |
| Generate getter/setter | Alt+Insert (Cmd+N en Mac) |
| Reformat code | Ctrl+Alt+L (Cmd+Alt+L en Mac) |

---

## ✅ Checklists por Fase

### Fase 2: MVVM + Room
```
[ ] apt RecaderoDatabase.kt - crea BD
[ ] ✅ ProductEntity.kt productDAO.kt
[ ] ✅ ListaCompraEntity.kt listaDAO.kt
[ ] ✅ ProductRepository.kt + ListaCompraRepository.kt
[ ] ✅ ListasCompraViewModel.kt + ProductViewModel.kt
[ ] Gradle build sin errores
[ ] Git commit
```

### Fase 3: Kotlin + Screens
```
[ ] ListasCompraActivity.java → .kt
[ ] ListasCompraAdapter.kt created
[ ] ViewBinding en activity_listas_compra.xml
[ ] Navigation component setup
[ ] ProductSelectionActivity convertido
[ ] Gradle build sin errores
[ ] Git commit
```

### Fase 4: Full Kotlin
```
[ ] Todas activities convertidas a .kt
[ ] Cero AsyncTask (grep "AsyncTask" = 0)
[ ] Cero raw SQL (grep "rawQuery|execSQL" = 0)
[ ] Cero !! operators en producción
[ ] Cero .java files en main/src
[ ] Kotlin idioms aplicados (data classes, extensions)
[ ] Git commit
```

### Fase 5: Testing
```
[ ] Unit tests ViewModel (≥80% coverage)
[ ] Integration tests DAO
[ ] UI tests críticas
[ ] Memoria profiler (≤80MB steady)
[ ] Build time (≤120s clean)
[ ] Release tag v2.0.0-migration
[ ] Git commit + push
```

---

## 🔧 Troubleshooting Rápido

| Problema | Solución |
|----------|----------|
| **ViewBinding undefined** | `buildFeatures { viewBinding true }` en app/build.gradle |
| **ViewModel null** | Usar ViewModelProvider factory |
| **Corrutine timeout** | Verificar `viewModelScope.launch` (no GlobalScope) |
| **DAO import red** | Verificar `suspend fun` en DAO |
| **Room schema conflict** | Incrementar `version` en @Database |
| **Gradle sync lento** | Limpiar: `.gradletw clean --refresh-dependencies` |
| **Compilación falsa** | Invalidate Caches → Restart |

---

## 📊 Métricas Esperadas

| Métrica | Antes | Después | Target |
|---------|-------|---------|--------|
| LOC Java+Kotlin | 3000 | 2200 | -30% |
| Archivos .java | 30 | 0 | 0 |
| Build time | ? | ≤120s | Clean |
| Unit coverage | 0% | 80%+ | ≥80% |
| Memoria steady | ? | 80MB | ≤80MB |

---

## 🚀 Workflow típico por día

**Mañana**: Leer fase, crear estructura kotlin, crear primeras entidades

**Tarde**: Completar DAO, Repository, ViewModel, tests

**Noche**: Convertir Activity, crear Adapter, probar en emulator

**Repeat**: Siguientes 4-5 de Fases 2-5 (~10 días total)

---

**¡Éxito! 🎉 Pregunta cualquier duda en FAQ_Y_TROUBLESHOOTING.md**
