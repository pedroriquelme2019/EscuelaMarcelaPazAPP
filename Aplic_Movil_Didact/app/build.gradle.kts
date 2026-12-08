import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("kotlin-kapt")
    jacoco
}

// Credenciales del keystore: están en keystore.properties (raíz del proyecto Android).
// Se suben al repo SOLO porque la evaluación lo pide; en un proyecto real no se publican.
val propiedadesKeystore = Properties().apply {
    val archivo = rootProject.file("keystore.properties")
    if (archivo.exists()) FileInputStream(archivo).use { load(it) }
}

// true cuando se corre ./gradlew jacocoTestReport o jacocoCoverageVerification
val usarJacoco = gradle.startParameter.taskNames.any { it.contains("jacoco", ignoreCase = true) }

android {
    namespace = "com.example.aplic_movil_didact"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.aplic_movil_didact"
        minSdk = 24
        targetSdk = 35
        versionCode = 2
        versionName = "2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // URLs de los servicios. 10.0.2.2 es "localhost" del computador visto desde el EMULADOR.
        // Con teléfono físico: cambia 10.0.2.2 por la IP del computador (y agrégala en network_security_config.xml)
        buildConfigField("String", "MS_USUARIOS_URL", "\"http://10.0.2.2:8081/\"")
        buildConfigField("String", "MS_ACADEMICO_URL", "\"http://10.0.2.2:8082/\"")
        buildConfigField("String", "API_FERIADOS_URL", "\"https://api.boostr.cl/\"")
    }

    signingConfigs {
        create("release") {
            storeFile = rootProject.file(propiedadesKeystore.getProperty("storeFile", "keystore/escuela_marcela_paz.jks"))
            storePassword = propiedadesKeystore.getProperty("storePassword")
            keyAlias = propiedadesKeystore.getProperty("keyAlias")
            keyPassword = propiedadesKeystore.getProperty("keyPassword")
        }
    }

    buildTypes {
        debug {
            // La cobertura la mide el plugin jacoco de Gradle (ver abajo), no la instrumentación de AGP:
            // así el archivo .exec calza con las clases y Android Studio lo puede importar.
            enableUnitTestCoverage = false
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
    testCoverage {
        jacocoVersion = "0.8.12"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.kotlinx.coroutines.android)

    // Persistencia local (Room)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    kapt(libs.room.compiler)

    // Microservicios propios + API externa (Retrofit)
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp.logging)

    // Pruebas unitarias (JUnit + MockK + Kotest + Coroutines Test)
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotest.assertions)
    testImplementation(libs.kotlinx.coroutines.test)

    // Pruebas instrumentadas
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

// ---------------------------------------------------------------------------
// Cobertura de pruebas (JaCoCo) de la LÓGICA de la app:
// ViewModels, repositorios, dominio (POO + validaciones), sincronización y utils.
// No se mide: pantallas Compose (ui), recursos nativos (device), inyección (di),
// rutas, Activity/Application, configuración de Room/Retrofit y código generado.
//   ./gradlew jacocoTestReport          -> app/build/reports/jacoco/jacocoTestReport/html/index.html
//   ./gradlew jacocoCoverageVerification -> falla si la cobertura de líneas baja de 80%
// ---------------------------------------------------------------------------
jacoco {
    toolVersion = "0.8.12"
}

// Mismo motivo: el agente de JaCoCo en las pruebas solo va cuando se pide el reporte de JaCoCo
tasks.withType<Test>().configureEach {
    extensions.configure<org.gradle.testing.jacoco.plugins.JacocoTaskExtension> {
        isEnabled = usarJacoco
        excludes = listOf("jdk.internal.*")
    }
}

val exclusionesCobertura = listOf(
    "**/R.class", "**/R$*.class", "**/BuildConfig.*", "**/Manifest*.*",
    "**/*Test*.*", "android/**/*.*", "**/*_Impl*.*", "**/ComposableSingletons*.*",
    "**/ui/**", "**/device/**", "**/di/**", "**/navigation/**",
    "**/MainActivity*.*", "**/MpazApp*.*",
    "**/data/local/AppDatabase*.*", "**/data/remote/ApiFactory*.*"
)
val clasesLogica = fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/debug")) { exclude(exclusionesCobertura) }
val datosCobertura = fileTree(layout.buildDirectory) {
    include("outputs/unit_test_code_coverage/debugUnitTest/*.exec", "jacoco/testDebugUnitTest.exec")
}

tasks.register<JacocoReport>("jacocoTestReport") {
    group = "verification"
    description = "Corre las pruebas unitarias y genera el reporte de cobertura (HTML y XML)."
    dependsOn("testDebugUnitTest")
    reports {
        html.required.set(true)
        xml.required.set(true)
        csv.required.set(false)
    }
    classDirectories.setFrom(clasesLogica)
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(datosCobertura)
}

tasks.register<JacocoCoverageVerification>("jacocoCoverageVerification") {
    group = "verification"
    description = "Falla si la cobertura de líneas de la lógica es menor a 80%."
    dependsOn("jacocoTestReport")
    classDirectories.setFrom(clasesLogica)
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(datosCobertura)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}