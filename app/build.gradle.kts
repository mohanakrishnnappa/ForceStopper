plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.mohana.forcestopper"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.mohana.forcestopper"
        minSdk = 24
        targetSdk = 34
<<<<<<< Updated upstream
<<<<<<< HEAD
        versionCode = 6
        versionName = "2.2"
=======
        versionCode = 5
        versionName = "2.1"
>>>>>>> 7b5e53ac9f7a8f7c52c566d50b9c131e595882c2
=======
        versionCode = 7
        versionName = "2.2.1"
>>>>>>> Stashed changes
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
