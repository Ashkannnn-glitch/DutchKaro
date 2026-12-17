plugins {
    id("com.android.application") version "9.1.0"
}
android {
    namespace = "app.dutchkaro.ledger"
    compileSdk = 36
    defaultConfig {
        applicationId = "app.dutchkaro.ledger.preview"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
dependencies {
    implementation("androidx.activity:activity:1.10.1")
    testImplementation("junit:junit:4.13.2")
}
