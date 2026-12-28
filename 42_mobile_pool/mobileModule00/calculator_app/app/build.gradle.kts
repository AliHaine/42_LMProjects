plugins {
    id("com.android.application") version "9.5.3"
}

android {
    enableKotlin = false
    namespace = "com.ayagmur.calculatorapp"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 28
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation("com.udojava:EvalEx:2.7")
}