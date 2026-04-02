# Recadero - Gestión de Listas de la Compra

Recadero es una aplicación Android moderna diseñada para gestionar listas de la compra, productos y tiendas. Ha sido migrada a las últimas tecnologías de Android (Android 15+, AGP 9.1+, Room, Coroutines, Flow).

## 🚀 Guía Rápida: Compilación y Build

Este proyecto utiliza **Gradle KTS** (Kotlin Script) para la gestión de la construcción.

### Prerrequisitos
- **Android Studio Ladybug** o superior.
- **JDK 21** (configurado en el proyecto).
- **Android SDK 36** (API Level 36).

### Comandos útiles de Gradle

| Tarea | Comando | Descripción |
| :--- | :--- | :--- |
| **Limpiar** | `./gradlew clean` | Borra la carpeta de build anterior. |
| **Compilar** | `./gradlew assembleDebug` | Compila la aplicación y genera el APK de depuración. |
| **Instalar** | `./gradlew installDebug` | Compila e instala la app en el dispositivo conectado. |
| **Sync** | `./gradlew help` | Fuerza una sincronización básica de dependencias. |

---

## 🧪 Testing y Calidad

### 1. Tests Unitarios (Lógica de Negocio)
Ejecutan en la JVM de tu ordenador. Validan los ViewModels y la lógica sin necesidad de emulador.
- **Comando:** `./gradlew test`

### 2. Tests de Integración (Base de Datos)
Ejecutan en un dispositivo físico o emulador. Validan la persistencia en Room y relaciones de BD.
- **Comando:** `./gradlew connectedAndroidTest`

### 3. Linting Estricto y Análisis Estático
El proyecto está configurado con **Android Lint** en modo estricto para garantizar la máxima calidad del código.

- **Comando de ejecución:**
  ```bash
  ./gradlew lint
  ```

#### Configuración de Calidad Aplicada:
Para evitar que código con problemas llegue a producción, se han activado las siguientes reglas en `app/build.gradle.kts`:
- **`abortOnError = true`**: El build fallará automáticamente si se detectan errores de Lint.
- **`warningsAsErrors = true`**: Todas las advertencias se tratan como errores (obliga a un código 100% limpio).
- **`checkAllWarnings = true`**: Se activan todas las inspecciones, incluso las opcionales.
- **`textReport = true`**: Los resultados se muestran directamente en la consola (stdout) durante el build.
- **Reporte HTML:** `app/build/reports/lint-results-debug.html`

---

### 4. Formateo Automático (Ktlint)
Para mantener el código limpio y corregir errores de estilo automáticamente:

- **Verificar estilo:** `./gradlew ktlintCheck`
- **Corregir automáticamente:** `./gradlew ktlintFormat`

---

## 📁 Estructura del Proyecto

El proyecto sigue una arquitectura **MVVM (Model-View-ViewModel)** y una estructura de paquetes organizada por capas:

```text
recadero/
├── app/
│   ├── src/main/java/org/sirantar/recadero/
│   │   ├── control/
│   │   │   ├── activity/   # Actividades (UI Controllers)
│   │   │   └── viewmodel/  # Lógica de UI (ProductoViewModel, ListaCompraViewModel)
│   │   ├── modelo/
│   │   │   ├── db/         # Room: Entidades, DAOs, Repositorios y Base de Datos
│   │   │   └── bean/       # Clases de datos (POJOs)
│   │   └── vistas/         # Fragmentos, Adapters y Componentes Visuales
│   └── src/test/           # Unit Tests (MockK, JUnit4)
│   └── src/androidTest/    # Instrumented Tests (Room Integration)
├── gradle/libs.versions.toml # Gestión centralizada de dependencias (Version Catalog)
└── build.gradle.kts         # Configuración de build raíz
```

### Tecnologías Clave:
- **Room Persistence**: Para el almacenamiento local con soporte para Foreign Keys y Cascade Deletes.
- **Kotlin Coroutines & Flow**: Para operaciones asíncronas y flujos de datos reactivos.
- **Jetpack ViewModel**: Gestión del estado de la UI orientada al ciclo de vida.
- **Material 3**: Diseño visual moderno y adaptativo.

---

## 🛠️ Configuración y Mantenimiento

- **Dependencias**: Se gestionan a través del archivo `gradle/libs.versions.toml`. Si necesitas actualizar una versión (ej. Room o Compose), hazlo allí.
- **Plugins**: El proyecto utiliza la configuración moderna de AGP 9.0+, donde el soporte de Kotlin está integrado en el plugin de Android.
