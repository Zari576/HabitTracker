plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.habittracker"
    compileSdk {
        version = release(37)
    }

    buildFeatures {
        // Включаем ViewBinding: для каждой разметки генерируется класс-«binding»
        viewBinding = true
    }

    defaultConfig {
        applicationId = "com.example.habittracker"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)

    testImplementation(libs.junit)
}
