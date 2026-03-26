plugins {
    alias(libs.plugins.android.application)
    // 1. AÑADIMOS EL PLUGIN DE FIREBASE
    id("com.google.gms.google-services")
}

android {
    namespace = "com.gtdigital.barberiahuesos"
    // Corregido: Usamos el número directo para evitar errores de compilación
    compileSdk = 36

    defaultConfig {
        applicationId = "com.gtdigital.barberiahuesos"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Librería para cargar imágenes de internet (Glide)
    implementation("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")

    // 2. AÑADIMOS EL BOM DE FIREBASE (Controlador de versiones)
    implementation(platform("com.google.firebase:firebase-bom:33.0.0"))

    // 3. AÑADIMOS LAS LIBRERÍAS ESPECÍFICAS
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-firestore") // Base de datos
    implementation("com.google.firebase:firebase-auth")      // Autenticación de clientes

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}