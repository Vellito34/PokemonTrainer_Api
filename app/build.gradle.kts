plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // Claves de navegación @Serializable (Navigation 3)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.example.pokemontrainer_api"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.pokemontrainer_api"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            // ▼▼▼ URL DEL SERVIDOR PUBLICADO (por defecto) ▼▼▼
            buildConfigField("String", "BASE_URL", "\"https://pokeapi.uttics.com/api/\"")
            // Para Laravel local en el emulador usa en su lugar:
            // buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8000/api/\"")
        }
        release {
            // ▼▼▼ URL DEL SERVIDOR PUBLICADO ▼▼▼
            buildConfigField("String", "BASE_URL", "\"https://pokeapi.uttics.com/api/\"")
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
        buildConfig = true   // obligatorio para generar BuildConfig.BASE_URL
    }
}

dependencies {
    // Base del proyecto
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    // Compose (el BOM controla las versiones de Compose y Material 3)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    // ViewModel + StateFlow en Compose
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Navegación: Navigation 3 (reemplaza a navigation-compose)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    // Un ViewModelStore por pantalla (NavEntry)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    // Serializar las claves para sobrevivir a rotación y muerte del proceso
    implementation(libs.kotlinx.serialization.core)

    // Red: Retrofit + OkHttp + Gson
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)

    // Imágenes remotas (sprites de Pokémon)
    implementation(libs.coil.compose)

    // Persistencia del token
    implementation(libs.androidx.datastore.preferences)

    // Corrutinas
    implementation(libs.kotlinx.coroutines.android)

    // Pruebas
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
