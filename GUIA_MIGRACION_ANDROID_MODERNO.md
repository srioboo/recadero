# 📱 Guía de Migración: Android Moderno (Java → Kotlin + Actualización de Versiones)

## 📊 Estado Actual del Proyecto

**Versión compilada:** API 19 (Android 4.4)
**Versión objetivo:** API 20+ (recomendado API 34+)
**Gradle Plugin:** 1.0.0 (2014) → necesita 8.0.0+ (2023)
**Language:** Java → Kotlin
**Build System:** Gradle (legacy syntax) → Modern Gradle 8.x

---

## 🎯 Plan de Migración Integral

### **Fase 1: Preparación del Entorno (1-2 días)**

#### 1.1 Actualizar Gradle y AGP (Android Gradle Plugin)

```groovy
// build.gradle (raíz)
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath 'com.android.tools.build:gradle:8.1.0'  // Última versión estable
        classpath 'org.jetbrains.kotlin:kotlin-gradle-plugin:1.9.20'
    }
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}
```

#### 1.2 Actualizar build.gradle del app

```groovy
plugins {
    id 'com.android.application'
    id 'kotlin-android'
    id 'kotlin-kapt'
}

android {
    namespace = "org.sirantar.recadero"
    compileSdk 34  // API actual recomendada
    
    defaultConfig {
        applicationId "org.sirantar.recadero"
        minSdk 24  // Android 7.0+ (soporte 98% de dispositivos)
        targetSdk 34
        versionCode 1
        versionName "2.0.0"
    }
    
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_11
        targetCompatibility JavaVersion.VERSION_11
    }
    
    kotlinOptions {
        jvmTarget = "11"
    }
    
    buildTypes {
        release {
            minifyEnabled true
            shrinkResources true
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }
}

dependencies {
    // Core Android
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'androidx.core:core-ktx:1.12.0'
    implementation 'androidx.activity:activity-ktx:1.8.0'
    implementation 'androidx.fragment:fragment-ktx:1.6.1'
    
    // UI Moderno
    implementation 'com.google.android.material:material:1.10.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    
    // Lifecycle & ViewModel (MVVM)
    implementation 'androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.1'
    implementation 'androidx.lifecycle:lifecycle-livedata-ktx:2.6.1'
    implementation 'androidx.lifecycle:lifecycle-runtime-ktx:2.6.1'
    
    // Room Database (reemplazo para SQLite puro)
    implementation 'androidx.room:room-runtime:2.6.1'
    kapt 'androidx.room:room-compiler:2.6.1'
    implementation 'androidx.room:room-ktx:2.6.1'
    
    // Coroutines
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3'
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3'
    
    // Kotlin
    implementation 'org.jetbrains.kotlin:kotlin-stdlib:1.9.20'
    
    // Testing
    testImplementation 'junit:junit:4.13.2'
    androidTestImplementation 'androidx.test.espresso:espresso-core:3.5.1'
    androidTestImplementation 'androidx.test.ext:junit:1.1.5'
}
```

---

### **Fase 2: Migración a AndroidX (1 día)**

#### 2.1 Actualizar el Manifest

```xml
<!-- Cambiar de support library a AndroidX -->
<!-- ANTES: android:minSdkVersion="14" -->
<!-- AHORA: minSdk en build.gradle -->
```

#### 2.2 Cambios principales en código:

| Antes (Support Library) | Después (AndroidX) |
|------------------------|--------------------|
| `android.support.v4.app.Fragment` | `androidx.fragment.app.Fragment` |
| `android.support.v4.app.FragmentActivity` | `androidx.appcompat.app.AppCompatActivity` |
| `android.support.v4.widget.DrawerLayout` | `androidx.drawerlayout.widget.DrawerLayout` |
| `android.support.v4.app.ActionBarDrawerToggle` | `androidx.appcompat.app.ActionBarDrawerToggle` |
| `android.app.DialogFragment` | `androidx.fragment.app.DialogFragment` |
| `android.support.v4.view.ViewPager` | `androidx.viewpager.widget.ViewPager` |

---

### **Fase 3: Migración Java → Kotlin (3-4 días)**

#### 3.1 Estrategia de Migración

**Opción A (Recomendada): Gradual**
- Convertir archivos uno a uno
- Mantener compatibilidad Java ↔ Kotlin
- IDE: Android Studio puede convertir automáticamente

**Opción B: Completa**
- Convertir todo el proyecto de una vez
- Requiere más testing

#### 3.2 Actividades (Ejemplo: ListasCompraActivity.kt)

```kotlin
package org.sirantar.recadero.control.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import org.sirantar.recadero.R
import org.sirantar.recadero.modelo.dao.ProductosDAO
import org.sirantar.recadero.modelo.dao.ListasCompraDAO

class ListasCompraActivity : AppCompatActivity() {
    
    private lateinit var viewPager: ViewPager2
    private lateinit var productosDAO: ProductosDAO
    private lateinit var listasDAO: ListasCompraDAO
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_listas_compra)
        
        viewPager = findViewById(R.id.view_pager)
        productosDAO = ProductosDAO(this)
        listasDAO = ListasCompraDAO(this)
        
        setupViewPager()
    }
    
    private fun setupViewPager() {
        // Implementar ViewPager2
    }
    
    override fun onDestroy() {
        super.onDestroy()
        productosDAO.close()
        listasDAO.close()
    }
}
```

#### 3.3 DAOs → Room Database

**Antes (SQLite puro):**
```java
public class ProductosDAO extends RecaderoSQLHelper implements IProductosDAO {
    private SQLiteDatabase database;
    // ... métodos CRUD manuales
}
```

**Después (Room):**
```kotlin
@Entity(tableName = "productos")
data class Producto(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "_id") val id: Long = 0,
    @ColumnInfo(name = "nom_prod") val nombre: String,
    @ColumnInfo(name = "precio") val precio: BigDecimal,
    @ColumnInfo(name = "tienda") val tienda: String,
    @ColumnInfo(name = "marca") val marca: String,
    @ColumnInfo(name = "selected") val seleccionado: Boolean = false
)

@Dao
interface ProductoDao {
    @Insert
    suspend fun insert(producto: Producto)
    
    @Update
    suspend fun update(producto: Producto)
    
    @Delete
    suspend fun delete(producto: Producto)
    
    @Query("SELECT * FROM productos")
    fun getAllProductos(): Flow<List<Producto>>
    
    @Query("SELECT * FROM productos WHERE _id = :id")
    fun getProductoById(id: Long): Flow<Producto>
}

@Database(entities = [Producto::class], version = 1)
abstract class RecaderoDatabase : RoomDatabase() {
    abstract fun productoDao(): ProductoDao
    
    companion object {
        @Volatile
        private var INSTANCE: RecaderoDatabase? = null
        
        fun getDatabase(context: Context): RecaderoDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context,
                    RecaderoDatabase::class.java,
                    "recadero.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
```

#### 3.4 Fragments Modernos

```kotlin
package org.sirantar.recadero.vistas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import org.sirantar.recadero.databinding.FragmentListaCompraBinding

class ListaCompraFragment : Fragment() {
    
    private val viewModel: ListaCompraViewModel by viewModels()
    private var _binding: FragmentListaCompraBinding? = null
    private val binding get() = _binding!!
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListaCompraBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        lifecycleScope.launch {
            viewModel.productos.collect { productos ->
                // Actualizar UI con LiveData/StateFlow
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
```

#### 3.5 ViewModel (MVVM Architecture)

```kotlin
package org.sirantar.recadero.control.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.sirantar.recadero.modelo.dao.ProductoDao
import org.sirantar.recadero.modelo.bean.Producto

class ListaCompraViewModel(private val productoDao: ProductoDao) : ViewModel() {
    
    private val _productos = MutableStateFlow<List<Producto>>(emptyList())
    val productos: StateFlow<List<Producto>> = _productos.asStateFlow()
    
    init {
        loadProductos()
    }
    
    private fun loadProductos() {
        viewModelScope.launch {
            productoDao.getAllProductos().collect { productos ->
                _productos.value = productos
            }
        }
    }
    
    fun addProducto(producto: Producto) {
        viewModelScope.launch {
            productoDao.insert(producto)
        }
    }
    
    fun deleteProducto(producto: Producto) {
        viewModelScope.launch {
            productoDao.delete(producto)
        }
    }
}
```

---

### **Fase 4: Modernización de la UI (2-3 días)**

#### 4.1 Layout Binding

```xml
<!-- activity_listas_compra.xml -->
<?xml version="1.0" encoding="utf-8"?>
<layout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto">
    
    <data>
        <variable
            name="viewModel"
            type="org.sirantar.recadero.control.viewmodel.ListaCompraViewModel" />
    </data>
    
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical">
        
        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/productos_recycler"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager" />
        
    </LinearLayout>
</layout>
```

#### 4.2 RecyclerView Modern (reemplazo para ListView/Adapter antiguo)

```kotlin
package org.sirantar.recadero.vistas.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import org.sirantar.recadero.databinding.ItemProductoBinding
import org.sirantar.recadero.modelo.bean.Producto

class ProductoAdapter(
    private val onProductoClick: (Producto) -> Unit,
    private val onDeleteClick: (Producto) -> Unit
) : ListAdapter<Producto, ProductoAdapter.ProductoViewHolder>(DiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
        return ProductoViewHolder(
            ItemProductoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }
    
    override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class ProductoViewHolder(private val binding: ItemProductoBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(producto: Producto) {
            binding.apply {
                nombreProducto.text = producto.nombre
                precioProducto.text = "€${producto.precio}"
                
                root.setOnClickListener { onProductoClick(producto) }
                deleteButton.setOnClickListener { onDeleteClick(producto) }
            }
        }
    }
    
    private class DiffCallback : DiffUtil.ItemCallback<Producto>() {
        override fun areItemsTheSame(oldItem: Producto, newItem: Producto) =
            oldItem.id == newItem.id
        
        override fun areContentsTheSame(oldItem: Producto, newItem: Producto) =
            oldItem == newItem
    }
}
```

---

### **Fase 5: Asynchronous Programming (2 días)**

#### 5.1 Reemplazar AsyncTask → Coroutines

```kotlin
// ANTES: AsyncTask
class CargarProductosTask(val listener: OnTaskCompleted) : 
    AsyncTask<Unit, Unit, List<Producto>>() {
    override fun doInBackground(vararg params: Unit?): List<Producto> {
        return productoDAO.getAllProductos()
    }
    override fun onPostExecute(result: List<Producto>) {
        listener.onTaskCompleted(result)
    }
}

// DESPUÉS: Coroutines
viewModelScope.launch(Dispatchers.Default) {
    val productos = productoDao.getAllProductos()
    withContext(Dispatchers.Main) {
        updateUI(productos)
    }
}
```

---

### **Fase 6: Testing y QA (2-3 días)**

```kotlin
// Test unitarios
@Test
fun testAddProducto() = runTest {
    val producto = Producto(nombre = "Leche", precio = BigDecimal("2.50"))
    productoDao.insert(producto)
    
    val allProductos = productoDao.getAllProductos().first()
    assertThat(allProductos).contains(producto)
}

// Test de UI
@RunWith(AndroidJUnit4::class)
class ListaCompraActivityTest {
    @get:Rule
    val activityRule = ActivityScenarioRule(ListasCompraActivity::class.java)
    
    @Test
    fun testActivityLaunches() {
        onView(withId(R.id.view_pager)).check(matches(isDisplayed()))
    }
}
```

---

## 📋 Checklist de Migración

### Pre-Migración
- [ ] Backup completo del proyecto
- [ ] Control de versión actualizado (git)
- [ ] Testing suite lista

### Fase 1: Gradle
- [ ] build.gradle raíz actualizado a Gradle 8.x
- [ ] AGP actualizado a 8.1.0+
- [ ] Kotlin Gradle Plugin añadido
- [ ] Dependencias AndroidX en build.gradle del app

### Fase 2: AndroidX
- [ ] Todas las imports de support library reemplazadas
- [ ] Manifest actualizado
- [ ] Proyecto compilable

### Fase 3: Kotlin
- [ ] Todas las Activities convertidas a Kotlin
- [ ] Todos los Fragments convertidos a Kotlin
- [ ] DAOs convertidos
- [ ] Beans/Models convertidos

### Fase 4: Arquitectura Moderna
- [ ] Room Database implementada
- [ ] ViewModels creados
- [ ] LiveData/StateFlow integrados
- [ ] Coroutines implementadas

### Fase 5: UI
- [ ] RecyclerView adapters modernizados
- [ ] View Binding implementado
- [ ] Layouts optimizados

### Fase 6: Testing
- [ ] Tests unitarios pasando
- [ ] Tests de UI pasando
- [ ] Testing de integración completado

### Post-Migración
- [ ] APK compilado sin warnings
- [ ] Tested en múltiples dispositivos (API 24+)
- [ ] Documentación actualizada

---

## ⚙️ Comandos Útiles

```bash
# Generar APK final
./gradlew clean build

# Ejecutar tests
./gradlew test

# Ejecutar tests UI
./gradlew connectedAndroidTest

# Linting
./gradlew lint

# Actualizar Gradle Wrapper
./gradlew wrapper --gradle-version 8.1

# Inspeccionar dependencias
./gradlew dependencies

# Proguard/R8 (optimización)
./gradlew assembleRelease
```

---

## 🎓 Recursos y Referencias

### Documentación Oficial
- [AndroidX Migration Guide](https://developer.android.com/jetpack/androidx/migrate)
- [Kotlin on Android](https://kotlinlang.org/docs/android-overview.html)
- [Room Database](https://developer.android.com/training/data-storage/room)
- [ViewModel & LiveData](https://developer.android.com/topic/libraries/architecture)
- [Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)

### Herramientas
- Android Studio Bumblebee+ (tiene conversor Java → Kotlin automático)
- Android Lint (detecta deprecaciones)
- Gradle Build Analyzer

### Ejemplos de Proyectos
- Google Sunflower (arquitectura MVVM moderna)
- Now in Android (ejemplo actualizado)
- Google Samples en GitHub

---

## 🚀 Próximos Pasos Recomendados

1. **Inmediato**: Hacer backup, actualizar Gradle
2. **Semana 1**: Migrar a AndroidX, convertir Activities principales
3. **Semana 2**: Implementar Room, agregar ViewModels
4. **Semana 3**: Modernizar UI, agregar tests
5. **Semana 4**: QA, optimización, publicación

---

## ⚠️ Consideraciones Importantes

### Compatibilidad
- **minSdk**: Pasar de 14 a 24+ (2016+)
- **targetSdk**: Debe ser 34+ (2023)
- Permisos: Runtime permissions si minSdk < 23

### Performance
- Room es más eficiente que SQLite puro
- Coroutines evitan ANR (Application Not Responding)
- ViewBinding elimina reflexión

### Seguridad
- ProGuard/R8 obligatorio en release
- Actualizar todas las librerías
- Revisar permisos requeridos

---

**Documento preparado para:** Android 4.4 (API 19) → Android 14 (API 34)
**Tiempo estimado:** 2-3 semanas
**Complejidad:** Media (20 archivos Java, SQLite puro)

