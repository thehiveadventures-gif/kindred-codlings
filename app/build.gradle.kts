plugins { id("com.android.application") }
android {
    namespace = "com.kindred.codlings"
    buildFeatures { buildConfig = true }
    compileSdk = 35
    defaultConfig {
        applicationId = "com.kindred.codlings"
        minSdk = 26
        targetSdk = 35
        versionCode = 8
        versionName = "0.7.0-illustrated-companions-alpha"
        testInstrumentationRunner = providers.gradleProperty("kindredTestRunner").getOrElse("com.kindred.codlings.DeviceAcceptance")
    }
    signingConfigs {
        create("kindred") {
            val keyPath = System.getenv("KINDRED_KEYSTORE")
            if (!keyPath.isNullOrBlank()) {
                storeFile = file(keyPath)
                storePassword = System.getenv("KINDRED_KEY_PASSWORD")
                keyAlias = "kindred"
                keyPassword = System.getenv("KINDRED_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        getByName("debug") {
            if (!System.getenv("KINDRED_KEYSTORE").isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("kindred")
            }
        }
        getByName("release") {
            signingConfig = signingConfigs.getByName("kindred")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}


dependencies {
    implementation("com.google.zxing:core:3.5.3")
    implementation("androidx.core:core:1.15.0")
    implementation("com.google.mlkit:genai-prompt:1.0.0-beta4")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
