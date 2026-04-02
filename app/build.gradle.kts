// Archivo: app/build.gradle.kts
// Configuración moderna del módulo app con Kotlin y AndroidX
import org.jlleitschuh.gradle.ktlint.tasks.KtLintCheckTask
import org.jlleitschuh.gradle.ktlint.tasks.KtLintFormatTask

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "org.sirantar.recadero"
    compileSdk = 36

    defaultConfig {
        applicationId = "org.sirantar.recadero"
        minSdk = 34
        targetSdk = 36
        versionCode = 1
        versionName = "2.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            isDebuggable = true
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }

    lint {
        textReport = true
        textOutput = file("linter-info")
        abortOnError = true
        checkAllWarnings = true
        warningsAsErrors = true
        checkDependencies = true
        baseline = file("lint-baseline.xml")
    }
}

// CONFIGURACIÓN DE RUTAS FORZADAS PARA KTLINT
ktlint {
    android = true
    verbose = true
    outputToConsole = true
    ignoreFailures = false

    reporters {
        reporter(org.jlleitschuh.gradle.ktlint.reporter.ReporterType.PLAIN)
    }
}

// SOLUCIÓN AL "no actions": Forzado manual de archivos en las tareas de Ktlint
afterEvaluate {
    tasks.withType<KtLintCheckTask>().configureEach {
        setSource(
            fileTree(projectDir) {
                include("src/**/*.kt")
                include("*.kts")
                exclude("**/generated/**")
                exclude("build/**")
            },
        )
    }
    tasks.withType<KtLintFormatTask>().configureEach {
        setSource(
            fileTree(projectDir) {
                include("src/**/*.kt")
                include("*.kts")
                exclude("**/generated/**")
                exclude("build/**")
            },
        )
    }
}

// Hook de compilación
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    dependsOn("ktlintFormat")
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.drawerlayout)
    implementation(libs.androidx.viewpager)
    implementation(libs.androidx.viewpager2)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.adaptive.navigation.suite)

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.recyclerview)
    ksp(libs.androidx.room.compiler)

    // Testing
    testImplementation(libs.junit)
    testImplementation("io.mockk:mockk:1.14.9")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
    testImplementation("androidx.arch.core:core-testing:2.2.0")

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
