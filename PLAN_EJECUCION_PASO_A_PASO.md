# 📋 Plan de Ejecución Detallado - Migración a Android Moderno

## Semana 1: Preparación del Entorno

### Día 1-2: Actualizar Gradle y Dependencias

#### Paso 1: Crear backup completo - DONE
```bash
# Terminal
cd /Users/salrio/WORK/recadero
git commit -am "Backup antes de migración"
git tag backup-$(date +%Y%m%d-%H%M%S)
```

#### Paso 2: Actualizar build.gradle raíz - DONE
**Archivo:** `build.gradle` (línea 1-16)

Cambiar:
```groovy
// ACTUAL
buildscript {
    repositories {
        mavenCentral()
    }
    dependencies {
        classpath 'com.android.tools.build:gradle:1.0.0'
    }
}
```

Por:
```groovy
// NUEVO
plugins {
    id 'com.android.application' version '8.1.0' apply false
    id 'com.android.library' version '8.1.0' apply false
    id 'org.jetbrains.kotlin.android' version '1.9.20' apply false
}

buildscript {
    repositories {
        google()
        mavenCentral()
    }
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}
```

#### Paso 3: Actualizar build.gradle del app - DONE
**Archivo:** `app/build.gradle` (línea 1-23)

Reemplazar COMPLETAMENTE por:
```groovy
plugins {
    id 'com.android.application'
    id 'kotlin-android'
    id 'kotlin-kapt'
}

android {
    namespace = "org.sirantar.recadero"
    compileSdk 34
    
    defaultConfig {
        applicationId "org.sirantar.recadero"
        minSdk 24
        targetSdk 34
        versionCode 1
        versionName "2.0.0"
        testInstrumentationRunner "androidx.test.runner.AndroidJUnitRunner"
    }
    
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_11
        targetCompatibility JavaVersion.VERSION_11
    }
    
    kotlinOptions {
        jvmTarget = "11"
    }
    
    buildTypes {
        debug {
            debuggable true
        }
        release {
            minifyEnabled true
            shrinkResources true
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }
    
    buildFeatures {
        viewBinding true
    }
}

dependencies {
    // Core Android
    implementation 'androidx.core:core-ktx:1.12.0'
    implementation 'org.jetbrains.kotlin:kotlin-stdlib:1.9.20'
    
    // AndroidX & AppCompat
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'androidx.activity:activity-ktx:1.8.0'
    implementation 'androidx.fragment:fragment-ktx:1.6.1'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    
    // Material Design
    implementation 'com.google.android.material:material:1.10.0'
    
    // Navigation & ViewPager
    implementation 'androidx.viewpager2:viewpager2:1.0.0'
    implementation 'androidx.drawerlayout:drawerlayout:1.2.0'
    
    // Architecture Components
    implementation 'androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.1'
    implementation 'androidx.lifecycle:lifecycle-livedata-ktx:2.6.1'
    implementation 'androidx.lifecycle:lifecycle-runtime-ktx:2.6.1'
    
    // Room Database
    implementation 'androidx.room:room-runtime:2.6.1'
    kapt 'androidx.room:room-compiler:2.6.1'
    implementation 'androidx.room:room-ktx:2.6.1'
    
    // RecyclerView
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
    
    // Coroutines
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3'
    
    // Testing
    testImplementation 'junit:junit:4.13.2'
    androidTestImplementation 'androidx.test.ext:junit:1.1.5'
    androidTestImplementation 'androidx.test.espresso:espresso-core:3.5.1'
}
```

#### Paso 4: Sincronizar Gradle - DONE
```bash
# En Android Studio o terminal
./gradlew clean
./gradlew sync
```

### Día 3: Migración a AndroidX

#### Paso 5: Usar herramienta de Android Studio - DONE
En Android Studio:
1. `Tools` → `Android` → `Migrate to AndroidX`
2. Dejar que la herramienta automática haga los cambios
3. Revisar cambios en `git diff`

**Los cambios principales serán en:**
- `AndroidManifest.xml`: eliminar `android:minSdkVersion`
- Imports en todos los archivos Java

### Día 4-5: Preparar estructura de Kotlin

#### Paso 6: Crear estructura de directorios - DONE
```bash
mkdir -p app/src/main/java/org/sirantar/recadero/modelo/db
mkdir -p app/src/main/java/org/sirantar/recadero/control/viewmodel
touch app/src/main/java/org/sirantar/recadero/modelo/db/RecaderoDatabase.kt
touch app/src/main/java/org/sirantar/recadero/control/viewmodel/BaseViewModel.kt
```

#### Paso 7: Crear archivos base de Room Database - DONE
Copiar contenido de `EJEMPLOS_ROOM_DATABASE.kt` a:
- `app/src/main/java/org/sirantar/recadero/modelo/db/RecaderoDatabase.kt`

---

## Semana 2: Migración a Kotlin

### Día 6-7: Convertir ActivityBase y Beans

#### Paso 8: Convertir beans/modelos - DONE
**Archivos a convertir:**
- `Productos.java` → `Producto.kt` (como data class)
- `Tiendas.java` → `Tienda.kt`
- `ListasCompra.java` → `ListaCompra.kt`

**Ejemplo (Productos.java → Producto.kt):**

Antes (Java):
```java
package org.sirantar.recadero.modelo.bean;

public class Productos {
    private long _id;
    private String nomProd;
    private BigDecimal precio;
    private String tienda;
    private String marca;
    private boolean selected;
    
    // Getters y setters...
}
```

Después (Kotlin):
```kotlin
package org.sirantar.recadero.modelo.bean

import java.math.BigDecimal

data class Productos(
    val _id: Long = 0,
    val nomProd: String,
    val precio: BigDecimal,
    val tienda: String,
    val marca: String,
    val selected: Boolean = false
)
```

**Comando automático en Android Studio:**
1. Click derecho en archivo Java
2. `Convert` → `Convert to Kotlin`

#### Paso 9: Crear base de ViewModels - DONE
Crear `app/src/main/java/org/sirantar/recadero/control/viewmodel/RecaderoViewModel.kt`:

```kotlin
package org.sirantar.recadero.control.viewmodel

import androidx.lifecycle.ViewModel

abstract class RecaderoViewModel : ViewModel() {
    // Métodos comunes a todos los ViewModels
}
```

### Día 8-9: Convertir DAOs a Room

#### Paso 10: Reemplazar ProductosDAO.java - DONE
**Ubicación:** `app/src/main/java/org/sirantar/recadero/modelo/dao/ProductosDAO.java`

Eliminar archivo y crear:
- `app/src/main/java/org/sirantar/recadero/modelo/db/ProductoEntity.kt`
- `app/src/main/java/org/sirantar/recadero/modelo/db/ProductoDao.kt`
- `app/src/main/java/org/sirantar/recadero/modelo/db/ProductoRepository.kt`

Copiar de `EJEMPLOS_ROOM_DATABASE.kt`

#### Paso 11: Reemplazar ListasCompraDAO.java - DONE
Aplicar mismo patrón que ProductosDAO

### Día 10: Convertir Activities

#### Paso 12: Convertir ListasCompraActivity.java

En Android Studio:
1. Click derecho en `ListasCompraActivity.java`
2. `Refactor` → `Convert Java File to Kotlin`
3. Aplicar cambios de AndroidX manualmente
4. Cambiar `extends FragmentActivity` → `extends AppCompatActivity`
5. Cambiar `android.support.*` imports → `androidx.*` imports

Usar de referencia: `EJEMPLOS_KOTLIN_MIGRACION.kt`

**Cambios específicos:**
```kotlin
// ANTES
import android.support.v4.app.FragmentActivity;
import android.support.v4.view.ViewPager;
import android.support.v4.app.ActionBarDrawerToggle;

// DESPUÉS
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import androidx.appcompat.app.ActionBarDrawerToggle
```

#### Paso 13: Convertir todas las demás Activities - DONE
Repetir proceso con:
- `ProductActivity.java`
- `ProductSelectionActivity.java`
- `TiendasActivity.java`
- `RecaderoMainActivity.java`
- `NavigationDrawerFragment.java`

### Dia 11-12: Convertir Fragments

#### Paso 14: Convertir ListaCompraFragment.java - DONE
1. Convertir a Kotlin automáticamente
2. Implementar ViewBinding
3. Usar lifecycleScope para coroutines

Referencia: `EJEMPLOS_FRAGMENTS_MODERNOS.kt`

**Cambios principales:**
```kotlin
// ANTES
import android.app.Fragment;
private ListView listView;
listView = (ListView) view.findViewById(R.id.list);

// DESPUÉS
import androidx.fragment.app.Fragment
private var _binding: FragmentListaCompraBinding? = null
private val binding get() = _binding!!
binding.listView  // Ya type-safe
```

#### Paso 15: Convertir Adapters - DONE
- `ListaProductosAdapter.java` → `ProductoAdapter.kt`
- `ComplexExpandableListAdapter.java` → `ComplexListAdapter.kt`

Cambiar de ArrayAdapter/BaseAdapter → ListAdapter con DiffUtil

---

## Semana 3: Arquitectura MVVM y Modernización

### Día 13-14: Crear ViewModels

#### Paso 16: ProductoViewModel - IN PROCESS
Crear: `app/src/main/java/org/sirantar/recadero/control/viewmodel/ProductoViewModel.kt`

Copiar de `EJEMPLOS_VIEWMODEL.kt`

#### Paso 17: ListaCompraViewModel - IN PROCESS
Crear: `app/src/main/java/org/sirantar/recadero/control/viewmodel/ListaCompraViewModel.kt`

### Día 15-16: Modernizar Layouts

#### Paso 18: Convertir layouts a ViewBinding
Para cada layout (`activity_*.xml` y `fragment_*.xml`):

1. Cambiar raíz a `<layout>`:
```xml
<!-- ANTES -->
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="...">
    ...
</LinearLayout>

<!-- DESPUÉS -->
<?xml version="1.0" encoding="utf-8"?>
<layout xmlns:android="..."
    xmlns:app="http://schemas.android.com/apk/res-auto">
    <data>
        <variable name="viewModel" type="..." />
    </data>
    <LinearLayout
        ...>
    </LinearLayout>
</layout>
```

2. Reemplazar views deprecadas:
   - `ListView` → `RecyclerView` - DONE
   - `android.support.v4.view.ViewPager` → `androidx.viewpager2.widget.ViewPager2` - DONE

### Día 17: Testes e Integración

#### Paso 19: Crear tests unitarios
Crear: `app/src/test/java/org/sirantar/recadero/control/viewmodel/ProductoViewModelTest.kt`

```kotlin
@RunWith(RobolectricTestRunner::class)
class ProductoViewModelTest {
    
    private lateinit var viewModel: ProductoViewModel
    private lateinit var repository: ProductoRepository
    
    @Before
    fun setup() {
        // Inicializar con mock
    }
    
    @Test
    fun testLoadProductos() {
        // Test
    }
}
```

#### Paso 20: Verificar compilación
```bash
./gradlew clean
./gradlew build
```

---

## Semana 4: Testing, QA y Publicación

### Día 18-19: Testing Completo

#### Paso 21: Ejecutar tests
```bash
# Tests unitarios
./gradlew test

# Tests de UI
./gradlew connectedAndroidTest

# Lint
./gradlew lint
```

#### Paso 22: Testing manual
1. Instalar APK en dispositivo físico con Android 7+ y Android 14
2. Probar todas las funcionalidades:
   - Crear lista de compra
   - Agregar producto
   - Editar producto
   - Eliminar producto
   - Navigation drawer

### Día 20: Optimización y Preparación Release

#### Paso 23: Proguard/R8 Configuration
Crear `app/proguard-rules.pro`:

```
# Keep application classes
-keep class org.sirantar.recadero.** { *; }

# Keep Room Database classes
-keep class * extends androidx.room.RoomDatabase
-keep @interface * { *; }

# Keep Kotlin metadata
-keepclassmembers class * extends kotlin.coroutines.Continuation {
    *;
}
```

#### Paso 24: Compilar versión Release
```bash
./gradlew assembleRelease
```

Archivo generado: `app/build/outputs/apk/release/app-release.apk`

---

## Checklist Final

### Antes de mergear a main:
- [X] Gradle sincroniza sin errores
- [ ] Proyecto compila sin warnings - only on
- [X] Todos los archivos convertidos a Kotlin
- [ ] Tests unitarios pasando (>80% cobertura)
- [ ] Tests UI pasando
- [ ] APK generado sin errores
- [ ] Tested en Android 7 (minSdk 24)
- [ ] Tested en Android 14 (targetSdk 34)
- [ ] Lint sin issues críticos
- [ ] ProGuard/R8 configurado

### Documentación:
- [ ] README actualizado con nueva estructura
- [ ] CHANGELOG creado
- [ ] Comentarios en código actualizados

### Post-Migración:
- [ ] Merge a main
- [ ] Tag release (v2.0.0)
- [ ] Deploy a Play Store

---

## Comandos Útiles de Referencia

```bash
# Limpiar build cache
./gradlew clean

# Sincronizar dependencias
./gradlew --refresh-dependencies

# Ver estructura de dependencias
./gradlew dependencies

# Ejecutar todos los tests
./gradlew test connectedAndroidTest

# Build debug APK
./gradlew assembleDebug

# Build release APK (firmado)
./gradlew assembleRelease

# Ver warnings de Lint
./gradlew lint

# Conectar a emulador y ejecutar tests
adb devices
./gradlew connectedAndroidTest
```

---

## Archivo de Configuración Recomendado

Crear `.gradle/gradle.properties`:
```properties
# Compiler
org.gradle.jvmargs=-Xmx2048m -XX:MaxPermSize=512m
org.gradle.daemon=true
org.gradle.parallel=true

# Kotlin
kotlin.code.style=official
```

---

**Total estimado: 3-4 semanas**
**Complejidad: Media (20 archivos Java)**
**Riesgo: Bajo (con commits frecuentes y tests)**

Guardar este documento y seguir paso a paso. ✅

