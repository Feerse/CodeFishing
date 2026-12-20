plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.codefishing"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.codefishing"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            // Versi "cheat" untuk demo/pengembangan. Panel cheat hanya tampil di build ini;
            // build release tetap bersih tanpa alat bantu tersebut.
            versionNameSuffix = "-cheat"
        }
        release {
            // Untuk menguji performa di HP: pilih varian "release" di Build Variants lalu Run.
            // Varian debug jauh lebih lambat (debuggable, tanpa profil optimasi, ART memakai JIT) dan
            // BUKAN ukuran yang tepat untuk menilai patah-patah. Kunci debug di bawah hanya agar varian
            // release bisa dipasang langsung saat uji lokal; ganti dengan keystore sendiri sebelum rilis.
            signingConfig = signingConfigs.getByName("debug")
            // R8 penuh: menyatukan kelas, membuang kode mati, dan mengoptimalkan bytecode. Tanpa ini
            // APK berisi 2 dex tanpa optimasi apa pun, jadi kelas dimuat lebih banyak dan startup
            // lebih lambat. Aturan bawaan Compose/Room/ProfileInstaller sudah ikut dari AAR-nya.
            optimization {
                enable = true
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
    ksp {
        arg("room.schemaLocation", "$projectDir/schemas")
    }
}

composeCompiler {
    reportsDestination = layout.buildDirectory.dir("compose_reports")
    metricsDestination = layout.buildDirectory.dir("compose_metrics")
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    // Memasang profil optimasi bawaan Compose/AndroidX saat pemasangan (release): mengurangi
    // patah-patah di pembukaan layar pertama kali dan mempercepat startup.
    implementation(libs.androidx.profileinstaller)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.junit)
    testImplementation(libs.json)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}