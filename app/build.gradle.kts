// Здесь я подключаю Android-приложение и Kotlin.
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    // Базовые параметры Android-проекта.
    namespace = "com.example.todolist"
    compileSdk = 36

    defaultConfig {
        // Минимальная и целевая версии Android для моего приложения.
        applicationId = "com.example.todolist"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            // Для простой учебной версии я отключил минификацию.
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    // Проект собираю под Java 17.
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    // Для XML-версии включаю ViewBinding, чтобы удобнее работать с разметкой.
    buildFeatures {
        viewBinding = true
    }

    // Убираю лишние служебные ресурсы из упаковки.
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // Основные зависимости приложения.
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.activity:activity-ktx:1.9.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.6")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("com.google.android.material:material:1.12.0")
}
