# 🚀 Guía Local de Ejecución - Migración Recadero a Android Moderno

**Rama**: `001-migrate-android-modern`  
**Fecha**: 17 de marzo de 2026  
**Tiempo Estimado**: 40-50 horas de desarrollo  
**Arquitectura**: Java (30 archivos) → Kotlin (MVVM + Room + Coroutines)

---

## 📋 Tabla de Contenidos

- [Fase 0: Setup](#fase-0-setup)
- [Fase 1: AndroidX](#fase-1-androidx)
- [Fase 2: MVVM + Room](#fase-2-mvvm--room)
- [Fase 3: Core Screens](#fase-3-core-screens)
- [Fase 4: Full Kotlin](#fase-4-full-kotlin)
- [Fase 5: Testing](#fase-5-testing)

---

## ⚠️ Pre-Requisitos

- ✅ Android Studio 2024.1+
- ✅ Android SDK (API 24-34)
- ✅ Gradle 8.4.0+
- ✅ Kotlin 1.9.22+
- ✅ 30+ GB disco disponible

**Verificación rápida**:
```bash
cd /Users/salrio/WORK/recadero
./gradlew --version  # Debe mostrar Gradle 8.x
```

---

## 🔄 Fase 0: Setup (2 días) ✅ ESTADO: PRE-CONFIGURADO

**Estado**: Build system ya está modernizado (Gradle 8.4.0, AGP, todas las dependencias AndroidX).

**Tu checklist**:
- [ ] Abrir proyecto en Android Studio
- [ ] Esperar a que Gradle sync complete
- [ ] Verificar: Build → Clean Project
- [ ] Verificar: Run → Build APK
- [ ] ✅ Si compila sin errores, pasar a Fase 1

**Si hay errores de gradle/kotlin**:
```bash
./gradlew clean
./gradlew build --info
```

---

## 🔄 Fase 1: AndroidX Migration (1 día) ✅ ESTADO: COMPLETADO

**Estado**: Ya NO hay imports de `android.support.*` - todos son `androidx.*`

**Tu checklist**:
- [ ] Verificar cero imports de support library:
  ```bash
  grep -r "import android.support" app/src/ || echo "✅ Cero support imports"
  ```
- [ ] Verificar proyecto compila sin deprecated warnings
- [ ] ✅ Pasar a Fase 2

---

## 🔄 Fase 2: MVVM + Room Infrastructure (3 días) ⏳ COMENZAR AQUÍ

**Estado**: Dependencias declaradas en build.gradle, pero código NO implementado

### Paso 1: Crear estructura de carpetas Kotlin

En Android Studio:
1. Click derecho en `app/src/main/kotlin/org/sirantar/recadero/`
2. New → Package para cada carpeta:
   - `database/entity/` (Room entities)
   - `database/dao/` (Room DAOs)
   - `database/` (Room database config)
   - `repository/` (Repository pattern)
   - `viewmodel/` (ViewModels)
   - `ui/adapter/` (RecyclerView adapters)

### Paso 2: Crear Room Entities

**Archivo**: `app/src/main/kotlin/org/sirantar/recadero/database/entity/ProductEntity.kt`

```kotlin
package org.sirantar.recadero.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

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

**Archivo**: `app/src/main/kotlin/org/sirantar/recadero/database/entity/ListaCompraEntity.kt`

```kotlin
package org.sirantar.recadero.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "lista_compra")
data class ListaCompraEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Int = 0,
    
    @ColumnInfo(name = "nombre")
    val nombre: String,
    
    @ColumnInfo(name = "fecha_creacion")
    val fechaCreacion: LocalDateTime = LocalDateTime.now(),
    
    @ColumnInfo(name = "usuario")
    val usuario: String? = null
)
```

### Paso 3: Crear Room DAOs

**Archivo**: `app/src/main/kotlin/org/sirantar/recadero/database/dao/ProductDAO.kt`

```kotlin
package org.sirantar.recadero.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import org.sirantar.recadero.database.entity.ProductEntity

@Dao
interface ProductDAO {
    @Query("SELECT * FROM producto ORDER BY nombre ASC")
    suspend fun getAllProducts(): List<ProductEntity>
    
    @Query("SELECT * FROM producto WHERE id = :id")
    suspend fun getProductById(id: Int): ProductEntity?
    
    @Query("SELECT * FROM producto WHERE categoria = :categoria")
    suspend fun getProductsByCategory(categoria: String): List<ProductEntity>
    
    @Insert
    suspend fun insertProduct(product: ProductEntity): Long
    
    @Update
    suspend fun updateProduct(product: ProductEntity): Int
    
    @Delete
    suspend fun deleteProduct(product: ProductEntity): Int
}
```

**Archivo**: `app/src/main/kotlin/org/sirantar/recadero/database/dao/ListaCompraDAO.kt`

```kotlin
package org.sirantar.recadero.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import org.sirantar.recadero.database.entity.ListaCompraEntity

@Dao
interface ListaCompraDAO {
    @Query("SELECT * FROM lista_compra ORDER BY nombre ASC")
    suspend fun getAllListas(): List<ListaCompraEntity>
    
    @Query("SELECT * FROM lista_compra WHERE id = :id")
    suspend fun getListaById(id: Int): ListaCompraEntity?
    
    @Insert
    suspend fun insertLista(lista: ListaCompraEntity): Long
    
    @Update
    suspend fun updateLista(lista: ListaCompraEntity): Int
    
    @Delete
    suspend fun deleteLista(lista: ListaCompraEntity): Int
}
```

### Paso 4: Crear Room Database

**Archivo**: `app/src/main/kotlin/org/sirantar/recadero/database/RecaderoDatabase.kt`

```kotlin
package org.sirantar.recadero.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import org.sirantar.recadero.database.dao.ListaCompraDAO
import org.sirantar.recadero.database.dao.ProductDAO
import org.sirantar.recadero.database.entity.ListaCompraEntity
import org.sirantar.recadero.database.entity.ProductEntity

@Database(
    entities = [ProductEntity::class, ListaCompraEntity::class],
    version = 1,
    exportSchema = false
)
abstract class RecaderoDatabase : RoomDatabase() {
    abstract fun productDAO(): ProductDAO
    abstract fun listaCompraDAO(): ListaCompraDAO
    
    companion object {
        @Volatile
        private var instance: RecaderoDatabase? = null
        
        fun getInstance(context: Context): RecaderoDatabase =
            instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    RecaderoDatabase::class.java,
                    "recadero.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
    }
}
```

### Paso 5: Crear Repositories

**Archivo**: `app/src/main/kotlin/org/sirantar/recadero/repository/ProductRepository.kt`

```kotlin
package org.sirantar.recadero.repository

import org.sirantar.recadero.database.dao.ProductDAO
import org.sirantar.recadero.database.entity.ProductEntity

class ProductRepository(private val productDAO: ProductDAO) {
    suspend fun getAllProducts(): List<ProductEntity> =
        productDAO.getAllProducts()
    
    suspend fun getProductById(id: Int): ProductEntity? =
        productDAO.getProductById(id)
    
    suspend fun insertProduct(product: ProductEntity): Long =
        productDAO.insertProduct(product)
    
    suspend fun updateProduct(product: ProductEntity): Int =
        productDAO.updateProduct(product)
    
    suspend fun deleteProduct(product: ProductEntity): Int =
        productDAO.deleteProduct(product)
}
```

**Archivo**: `app/src/main/kotlin/org/sirantar/recadero/repository/ListaCompraRepository.kt`

```kotlin
package org.sirantar.recadero.repository

import org.sirantar.recadero.database.dao.ListaCompraDAO
import org.sirantar.recadero.database.entity.ListaCompraEntity

class ListaCompraRepository(private val listaDAO: ListaCompraDAO) {
    suspend fun getAllListas(): List<ListaCompraEntity> =
        listaDAO.getAllListas()
    
    suspend fun getListaById(id: Int): ListaCompraEntity? =
        listaDAO.getListaById(id)
    
    suspend fun insertLista(lista: ListaCompraEntity): Long =
        listaDAO.insertLista(lista)
    
    suspend fun updateLista(lista: ListaCompraEntity): Int =
        listaDAO.updateLista(lista)
    
    suspend fun deleteLista(lista: ListaCompraEntity): Int =
        listaDAO.deleteLista(lista)
}
```

### Paso 6: Crear ViewModels

**Archivo**: `app/src/main/kotlin/org/sirantar/recadero/viewmodel/ListasCompraViewModel.kt`

```kotlin
package org.sirantar.recadero.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.sirantar.recadero.database.entity.ListaCompraEntity
import org.sirantar.recadero.repository.ListaCompraRepository

class ListasCompraViewModel(private val repository: ListaCompraRepository) : ViewModel() {
    
    private val _listas = MutableLiveData<List<ListaCompraEntity>>()
    val listas: LiveData<List<ListaCompraEntity>> = _listas
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    init {
        loadListas()
    }
    
    fun loadListas() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val listas = repository.getAllListas()
                _listas.value = listas
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun addLista(nombre: String) {
        viewModelScope.launch {
            val newLista = ListaCompraEntity(nombre = nombre)
            repository.insertLista(newLista)
            loadListas() // Refresh list
        }
    }
    
    fun deleteLista(lista: ListaCompraEntity) {
        viewModelScope.launch {
            repository.deleteLista(lista)
            loadListas() // Refresh list
        }
    }
}
```

**Archivo**: `app/src/main/kotlin/org/sirantar/recadero/viewmodel/ProductViewModel.kt`

```kotlin
package org.sirantar.recadero.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.sirantar.recadero.database.entity.ProductEntity
import org.sirantar.recadero.repository.ProductRepository

class ProductViewModel(private val repository: ProductRepository) : ViewModel() {
    
    private val _products = MutableLiveData<List<ProductEntity>>()
    val products: LiveData<List<ProductEntity>> = _products
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    init {
        loadProducts()
    }
    
    fun loadProducts() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val products = repository.getAllProducts()
                _products.value = products
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun addProduct(nombre: String, precio: Double = 0.0, categoria: String? = null) {
        viewModelScope.launch {
            val product = ProductEntity(nombre = nombre, precio = precio, categoria = categoria)
            repository.insertProduct(product)
            loadProducts()
        }
    }
    
    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            loadProducts()
        }
    }
}
```

### ✅ Fase 2 Checklist

- [ ] T201: ProductEntity created
- [ ] T202: ListaCompraEntity created
- [ ] T203: ProductDAO created
- [ ] T204: ListaCompraDAO created
- [ ] T205: RecaderoDatabase created
- [ ] T206-T207: ProductRepository created
- [ ] T208: ListaCompraRepository created
- [ ] T209: ListasCompraViewModel created
- [ ] T210: ProductViewModel created
- [ ] Gradle sync completes sin errores
- [ ] Commit: `git add -A && git commit -m "feat: add MVVM infrastructure (Room + ViewModel + Repository)"`

---

## 🔄 Fase 3: Core Screens Kotlin + MVVM (5 días) ⏳ PRÓXIMA

### Primer paso: Convertir ListasCompraActivity

1. En Android Studio: Right-click `ListasCompraActivity.java` → Convert to Kotlin
2. Verifica conversión automática
3. Si hay errores, ajusta imports y referencias manuales

**Patrón esperado**:

```kotlin
package org.sirantar.recadero.control.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import org.sirantar.recadero.databinding.ActivityListasCompraBinding
import org.sirantar.recadero.database.RecaderoDatabase
import org.sirantar.recadero.repository.ListaCompraRepository
import org.sirantar.recadero.viewmodel.ListasCompraViewModel

class ListasCompraActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityListasCompraBinding
    private lateinit var viewModel: ListasCompraViewModel
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // ViewBinding
        binding = ActivityListasCompraBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Database + Repository + ViewModel
        val database = RecaderoDatabase.getInstance(this)
        val repository = ListaCompraRepository(database.listaCompraDAO())
        viewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return ListasCompraViewModel(repository) as T
            }
        }).get(ListasCompraViewModel::class.java)
        
        // Setup RecyclerView
        val adapter = ListasCompraAdapter()
        binding.listasRecycler.layoutManager = LinearLayoutManager(this)
        binding.listasRecycler.adapter = adapter
        
        // Observe LiveData
        viewModel.listas.observe(this) { listas ->
            adapter.submitList(listas)
        }
        
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
        }
        
        // FAB to add new list
        binding.fab.setOnClickListener {
            viewModel.addLista("Nueva Lista ${System.currentTimeMillis()}")
        }
    }
}
```

### Crear RecyclerView Adapter

**Archivo**: `app/src/main/kotlin/org/sirantar/recadero/ui/adapter/ListasCompraAdapter.kt`

```kotlin
package org.sirantar.recadero.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import org.sirantar.recadero.databinding.ItemListaCompraBinding
import org.sirantar.recadero.database.entity.ListaCompraEntity

class ListasCompraAdapter : ListAdapter<ListaCompraEntity, ListasCompraAdapter.ViewHolder>(DiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemListaCompraBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class ViewHolder(private val binding: ItemListaCompraBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(lista: ListaCompraEntity) {
            binding.apply {
                titleText.text = lista.nombre
                dateText.text = lista.fechaCreacion.toString()
            }
        }
    }
    
    class DiffCallback : DiffUtil.ItemCallback<ListaCompraEntity>() {
        override fun areItemsTheSame(old: ListaCompraEntity, new: ListaCompraEntity) = old.id == new.id
        override fun areContentsTheSame(old: ListaCompraEntity, new: ListaCompraEntity) = old == new
    }
}
```

### Continuar conversión de otras Activities

Repite el patrón para:
- [ ] T305: ProductSelectionActivity
- [ ] T308: Setup ViewPager2
- [ ] T309: Implement Navigation component

---

## 🔄 Fase 4: Full Kotlin Conversion (5 días)

**Checklist batch**:
- [ ] T401: Convert remaining Activities java → kotlin
- [ ] T402: Remove all AsyncTask, replace with coroutines
- [ ] T403: Migrate Fragments to ViewBinding
- [ ] T404: Verify all DAOs use Room (not raw SQLite)
- [ ] T405: Convert Java utils to Kotlin (data classes, extensions)
- [ ] T406: Apply null-safety (`?.` instead of `!!`)
- [ ] T407: Verify zero .java files remain
- [ ] T408: Grep verify zero raw SQL (`rawQuery`, `execSQL`)

**Verificaciones**:
```bash
# Zero .java files
find app/src/main -name "*.java" | wc -l  # Must be 0

# Zero raw SQL
grep -r "rawQuery\|execSQL" app/src/main --include="*.kt"  # Must be empty

# Zero !! operators
grep -r "!!" app/src/main --include="*.kt" | grep -v test  # Must be minimal
```

---

## 🔄 Fase 5: Testing (3 días)

### Unit Tests

**Archivo**: `app/src/test/kotlin/org/sirantar/recadero/viewmodel/ListasCompraViewModelTest.kt`

```kotlin
package org.sirantar.recadero.viewmodel

import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.sirantar.recadero.database.entity.ListaCompraEntity
import org.sirantar.recadero.repository.ListaCompraRepository

// Mock repository
class FakeListaCompraRepository : ListaCompraRepository(null) { // Simplified for example
    private val listas = mutableListOf<ListaCompraEntity>()
    
    override suspend fun getAllListas(): List<ListaCompraEntity> = listas
    override suspend fun insertLista(lista: ListaCompraEntity): Long {
        listas.add(lista)
        return listas.size.toLong()
    }
}

@RunWith(AndroidJUnit4::class)
class ListasCompraViewModelTest {
    
    private lateinit var viewModel: ListasCompraViewModel
    private lateinit var repository: FakeListaCompraRepository
    
    @Before
    fun setup() {
        repository = FakeListaCompraRepository()
        viewModel = ListasCompraViewModel(repository)
    }
    
    @Test
    fun testLoadListas() = runTest {
        viewModel.loadListas()
        // Assert: listas should be empty initially
    }
    
    @Test
    fun testAddLista() = runTest {
        viewModel.addLista("Test List")
        // Assert: listas count increases
    }
}
```

### Integration Tests (Room DAO)

**Archivo**: `app/src/androidTest/kotlin/org/sirantar/recadero/database/ProductDAOTest.kt`

```kotlin
package org.sirantar.recadero.database

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.sirantar.recadero.database.entity.ProductEntity

@RunWith(AndroidJUnit4::class)
class ProductDAOTest {
    
    private lateinit var database: RecaderoDatabase
    
    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, RecaderoDatabase::class.java)
            .build()
    }
    
    @After
    fun teardown() {
        database.close()
    }
    
    @Test
    fun testInsertAndRetrieve() = runBlocking {
        val product = ProductEntity(nombre = "Test Product", precio = 10.0)
        val id = database.productDAO().insertProduct(product)
        
        val retrieved = database.productDAO().getProductById(id.toInt())
        assert(retrieved?.nombre == "Test Product")
    }
}
```

---

## ✅ Verificación Final

**Después de todas las fases**:

```bash
# Build final
./gradlew clean build

# Test coverage
./gradlew testDebugUnitTestCoverage

# Performance profile
./gradlew build --profile

# Metrics
cloc app/src/main/kotlin app/src/main/java

# Grep verification
grep -r "AsyncTask" app/src/main  # Must be 0
grep -r "android.support" app/src/main  # Must be 0
grep -r "rawQuery\|execSQL" app/src/main  # Must be 0
grep -r "!!" app/src/main --include="*.kt" | grep -v test  # Minimal
```

---

## 📞 Soporte & Troubleshooting

### "ViewBinding no generado"
- ✅ Solución: `buildFeatures { viewBinding true }` en app/build.gradle (YA presente)
- Rebuild project: `Build → Clean Project → Build → Make Project`

### "ViewModel no disponible"
- ✅ Solución: Importar `androidx.lifecycle.ViewModelProvider`
- Verify: `dependencies` en build.gradle tiene `lifecycle:lifecycle-viewmodel-ktx`

### "Room DAO errores de compilación"
- ✅ Solución: Verificar `suspend fun` en todas las operaciones
- Todos los métodos en DAO deben ser `suspend`

### "Corrutinas timeout"
- ✅ Solución: Usar `viewModelScope.launch` en ViewModel
- Nunca usar `GlobalScope.launch` en producción

---

## 🎯 Commits esperados por fase

```bash
# Fase 2
git commit -m "feat: add MVVM infrastructure (Room entities, DAOs, Repositories, ViewModels)"

# Fase 3
git commit -m "feat: convert ListasCompraActivity to Kotlin + MVVM with LiveData"
git commit -m "feat: add ListasCompraAdapter with ListAdapter pattern"
git commit -m "feat: implement Navigation component with NavController"

# Fase 4
git commit -m "refactor: convert all remaining Activities to Kotlin"
git commit -m "refactor: remove AsyncTask, migrate to coroutines"
git commit -m "refactor: apply Kotlin null-safety idioms (zero !! operators)"

# Fase 5
git commit -m "test: add ViewModels unit tests with 80%+ coverage"
git commit -m "test: add Room DAO integration tests"
git commit -m "docs: update migration guide, sync example files"
git commit -m "chore: create release tag v2.0.0-migration"
```

---

**¡Éxito en tu migración local! 🚀**

Cuando termines cada fase, ejecuta el checklist de verificación para asegurar que todo funciona correctamente.
