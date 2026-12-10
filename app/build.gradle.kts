plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.clawdpet"
    compileSdk = 34

    // Постоянная подпись: ключ лежит в репозитории, поэтому каждая новая сборка
    // имеет ту же подпись и ставится поверх старой без удаления.
    signingConfigs {
        getByName("debug") {
            storeFile = file("pet-debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    // Номер версии растёт сам: в GitHub Actions берётся номер запуска сборки.
    val runNumber = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()

    defaultConfig {
        applicationId = "com.example.clawdpet"
        minSdk = 26
        targetSdk = 34
        versionCode = runNumber
        versionName = "1.0." + runNumber
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
