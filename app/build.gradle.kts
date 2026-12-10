import java.util.Properties
import java.util.concurrent.TimeUnit

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)

}

android {
    namespace = "com.example.gestionmovilsolicitudes"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.gestionmovilsolicitudes"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // URLs de los microservicios. Se usa 127.0.0.1 + "adb reverse tcp:8081 tcp:8081" y "adb reverse tcp:8082 tcp:8082" porque Android 17 (API 37) bloquea 10.0.2.2 para las apps.
        // En un teléfono físico, reemplazar por la IP del computador en la red Wi-Fi (por ejemplo 192.168.1.20).
        buildConfigField("String", "USUARIOS_URL", "\"http://127.0.0.1:8081/\"")
        buildConfigField("String", "SOLICITUDES_URL", "\"http://127.0.0.1:8082/\"")
        // API externa pública (indicadores económicos de Chile)
        buildConfigField("String", "INDICADORES_URL", "\"https://mindicador.cl/\"")
    }

    // Firma del APK release. La ruta del .jks y las claves se leen de keystore.properties (en la raíz)
    // para no escribir contraseñas en este archivo. La ruta es relativa a la raíz del proyecto.
    val keystoreProps = Properties().apply {
        val archivo = rootProject.file("keystore.properties")
        if (archivo.exists()) archivo.inputStream().use { load(it) }
    }

    signingConfigs {
        if (keystoreProps.containsKey("storeFile")) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
            // Si no existe keystore.properties el release sale sin firmar (el proyecto igual compila)
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.coil.compose)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.coroutines.android)
    // Retrofit: microservicios Spring Boot y API externa
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

// Android 17 (API 37) no deja que las apps se conecten a 10.0.2.2 (red local).
// Por eso, antes de cada build se ejecuta "adb reverse" para los puertos de los microservicios:
// así la app usa 127.0.0.1:8081 / 127.0.0.1:8082 dentro del emulador y llega al computador.
// Si no hay emulador abierto, solo muestra un aviso y el build sigue normal.
val adbReverse = tasks.register("adbReverse") {
    group = "microservicios"
    description = "Redirige los puertos 8081 y 8082 del emulador al computador (adb reverse)."
    val adb = androidComponents.sdkComponents.adb
    doLast {
        val adbPath = adb.get().asFile.absolutePath
        listOf("8081", "8082").forEach { puerto ->
            try {
                val proceso = ProcessBuilder(adbPath, "reverse", "tcp:$puerto", "tcp:$puerto")
                    .redirectErrorStream(true)
                    .start()
                val salida = proceso.inputStream.bufferedReader().readText().trim()
                if (!proceso.waitFor(10, TimeUnit.SECONDS) || proceso.exitValue() != 0) {
                    logger.warn("adb reverse tcp:$puerto no se pudo aplicar (¿emulador abierto?): $salida")
                } else {
                    logger.lifecycle("adb reverse tcp:$puerto listo")
                }
            } catch (e: Exception) {
                logger.warn("adb reverse tcp:$puerto falló: ${e.message}")
            }
        }
    }
}
tasks.named("preBuild") { dependsOn(adbReverse) }
