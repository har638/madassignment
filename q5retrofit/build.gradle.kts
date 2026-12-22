plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.q5retrofit"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.q5retrofit"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // Default "new project" theme, colors and launcher icon shared by all apps
    sourceSets.getByName("main").res.directories.add("../common/res")
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
}
