plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.ecoruta"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.ecoruta"
        minSdk = 26 // Recomendado (Android 8.0+) para que corra en cualquier celular físico del equipo
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    // Tus dependencias actuales de Compose y Core
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Navegación y ViewModel en Compose
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.compose.material.icons.extended)

    // Room DB (Persistencia Offline-First - HU-11)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // DataStore (Preferencias de Tema, Alertas y Modo Invitado - HU-01 / HU-02)
    implementation(libs.androidx.datastore.preferences)

    // WorkManager (Sincronización automática en segundo plano - HU-11)
    implementation(libs.androidx.work.runtime.ktx)

    // Ubicación GPS (Validación física en estación - HU-08)
    implementation(libs.play.services.location)

    // Mapas OpenStreetMap (osmdroid, sin API Key)
    implementation(libs.osmdroid.android)

    // Carga de imágenes en Compose (Coil)
    implementation(libs.coil.compose)

    // Firebase Plan Spark Gratis (Auth + Firestore + Storage)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.storage)

    // Google Sign-In moderno (Credential Manager - HU-01)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)

    // Gemini IA SDK
    implementation(libs.generativeai)

    // Testing y Debug
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}