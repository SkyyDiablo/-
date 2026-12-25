plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.artem.greeting"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.artem.greeting"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"
    }
}

configurations.configureEach {
    resolutionStrategy.force(
        "androidx.core:core:1.19.0",
        "androidx.core:core-ktx:1.19.0",
        "org.jetbrains.kotlin:kotlin-stdlib:2.4.0"
    )
}

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-stdlib:2.4.0")
    implementation("com.kieronquinn.smartspacer:sdk-plugin:1.1.2")
    implementation("androidx.core:core-ktx:1.19.0")
    implementation("androidx.work:work-runtime-ktx:2.10.0")
}
