import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    jacoco
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.mastermartini"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.mastermartini"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

    }

    buildTypes {
        debug {
            // Mide la cobertura de las pruebas unitarias (JaCoCo)
            enableUnitTestCoverage = true
        }
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation("androidx.compose.material:material-icons-extended")
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.navigation:navigation-compose:2.8.9")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.media3:media3-exoplayer:1.8.0")
    implementation("androidx.media3:media3-ui:1.8.0")
    implementation("androidx.media3:media3-exoplayer-hls:1.8.0")
    implementation("androidx.compose.material:material-icons-extended:1.7.8")
    // Conexión con el backend (API Gateway en AWS)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    // Caché local del catálogo
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.mockwebserver)
    testImplementation(libs.kotlinx.coroutines.test)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
base {
    archivesName.set("MasterMartini")
}

// ---------- Cobertura de pruebas (JaCoCo) ----------
// Ejecutar:  gradlew jacocoTestReport
// Informe:   app/build/reports/jacoco/jacocoTestReport/html/index.html
// Mide la lógica (ViewModels, repositorios, modelos y validaciones). Se excluye lo que
// no es lógica de negocio o necesita un dispositivo: pantallas Compose, tema, navegación,
// Room generado y el reproductor (ExoPlayer).
jacoco {
    toolVersion = "0.8.13"
}

val excluidosCobertura = listOf(
    "**/R.class", "**/R$*.class", "**/BuildConfig.*", "**/Manifest*.*",
    "**/ui/**", "**/navigation/**", "**/MainActivity*",
    "**/data/local/**",
    "**/viewmodel/ReproductorViewModel*",
    "**/*\$\$serializer*", "**/*_Impl*", "**/*ComposableSingletons*"
)

tasks.register<JacocoReport>("jacocoTestReport") {
    group = "verification"
    description = "Informe de cobertura de las pruebas unitarias (debug)."
    dependsOn("testDebugUnitTest")
    reports {
        html.required.set(true)
        xml.required.set(true)
    }
    classDirectories.setFrom(
        fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/debug")) { exclude(excluidosCobertura) }
    )
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(
        fileTree(layout.buildDirectory) {
            include("outputs/unit_test_code_coverage/debugUnitTest/*.exec", "jacoco/testDebugUnitTest.exec")
        }
    )
}

// Falla si la cobertura de líneas baja del 80% (lo que exige la pauta).
// Ejecutar:  gradlew jacocoTestCoverageVerification
tasks.register<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
    group = "verification"
    description = "Comprueba que las pruebas cubran al menos el 80% de la lógica."
    dependsOn("jacocoTestReport")
    val informe = tasks.named<JacocoReport>("jacocoTestReport").get()
    classDirectories.setFrom(informe.classDirectories)
    sourceDirectories.setFrom(informe.sourceDirectories)
    executionData.setFrom(informe.executionData)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}
